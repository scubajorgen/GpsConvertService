/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package net.studioblueplanet.gpsconvertservice.converter;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.time.ZonedDateTime;
import java.time.ZoneId;
import java.util.List;
import net.studioblueplanet.gpsconvertservice.data.Track;
import net.studioblueplanet.gpsconvertservice.data.TrackPoint;
import net.studioblueplanet.gpsconvertservice.data.TrackPoint.TrackPointBuilder;
import net.studioblueplanet.gpsconvertservice.data.TrackSegment;
import net.studioblueplanet.gpsconvertservice.data.TrackSession;
import net.studioblueplanet.gpsconvertservice.generics.TimeZoneLookup;
import net.studioblueplanet.gpsconvertservice.generics.Toolbox;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Track converter, converts Ozi .plt file to Track instance
 * @author jorgen
 */
public class ConverterTrackOzi extends ConverterTrack
{
    private static final Logger             LOGGER                  = LogManager.getLogger(ConverterTrackOzi.class);
    
    private ZoneId                          timeZone; // Time zone based on first coordinate of the track
    
    public ConverterTrackOzi()
    {
        // Default values
        setCompressionMaxError(0.3);
        setSmoothingAccuracy(15.0);        
    }
    
    /**
     * The entry function of this class; converts the FIT data
     * @param deviceReference Device reference, usually its name
     * @param fileReference File reference, usually its file name
     * @param data The FIT file data
     * @return A Track instance
     */
    @Override
    public Track    convert(String deviceReference, String fileReference, byte[] data)
    {
        Track   track=null;
        String  line;
     
        BufferedReader reader   = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(data)));

        try
        {
            // line 0: OziExplorer Track Point File Version 2.1
            line                    =reader.readLine();
            String version          =line.substring(37);
            LOGGER.info("Processing OZI file version {}", version);
            
            if ("2.0".equals(version) || "2.1".equals(version))
            {
                // line 1: WGS 84
                line                    =reader.readLine();
                if (!"WGS 84".equals(line))
                {
                    LOGGER.error("Invalid map datum");
                }

                // line 2: Altitude is in feet - Skip
                line                    =reader.readLine();

                // line 3: Reserved 3 - Skip
                line                    =reader.readLine();

                // line 4: 0,2,255,OziCE Track Log File               ,1,0,2,8421376,60,0
                line                    =reader.readLine();
                String[] split          =line.split(",");
                String description      =split[3].trim();

                // line 5: [number of points]
                line                    =reader.readLine();
                int linesExpected       =Integer.parseInt(line);

                track                   =new Track(deviceReference, fileReference, compressionMaxError, smoothingAccuracy);
                track.setDescription(description);
                TrackSegment segment    =null;
                int count               =0;
                while(reader.ready())
                {
                    // Line 6++:   52.762073,   6.739994,1, -777.0,46108.4308434, 27-Mar-26, 10:20:24
                    line                        =reader.readLine();
                    split                       = line.split(",");
                    Double lat                  =Double.valueOf(split[0]);
                    Double lon                  =Double.valueOf(split[1]);
                    Boolean start               =false;
                    if ("1".equals(split[2]))
                    {
                        start=true;
                    }
                    Double elevation            =Double.valueOf(split[3]);
                    Double dateTime             =Double.valueOf(split[4]);
                    if ("2.1".equals(version))
                    {
                        String dateString           =split[5];
                        String timeString           =split[6];
                        LOGGER.debug("Point at {} {}", dateString, timeString);
                    }
                    TrackPointBuilder builder   =new TrackPointBuilder(lat, lon);
                    // Ozi timestamp is UTC
                    // https://docwiki.embarcadero.com/Libraries/Athens/en/System.TDateTime
                    builder.dateTime(Toolbox.tDateTimeToLocalDateTime(dateTime).atZone(ZoneId.of("UTC")));
                    if (!"-777.0".equals(split[3].trim()))
                    {
                        builder.elevation(elevation);
                    }
                    if (Boolean.TRUE.equals(start))
                    {
                        segment=track.appendTrackSegment();
                    }
                    segment.addTrackPoint(builder.build());
                    count++;
                }
                if (linesExpected>0 && count!=linesExpected)
                {
                    LOGGER.warn("Unexpected number of points; expected {}, found {}", linesExpected, count);
                }
                else
                {
                    LOGGER.info("Number of track points read: {}", count);
                }
                getTrackTimeZone(track);
                fillInTrackInfo(track);
            }
            else
            {
                LOGGER.error("Unsupported version of OZI file: {}", version);
            }
            
            
        }
        catch (IOException e)
        {
            
        }
        return track;
    }
    
    /**
     * This method tries to retrieve the timezone of the track, based 
     * on the location of the first track point
     * @param track 
     */
    private void getTrackTimeZone(Track track)
    {
        LOGGER.info("Retrieving timezone of track");
        List<TrackSegment> segments =track.getSegmentList();
        int numOfSegments           =segments.size();
        if (numOfSegments>0)
        {
            TrackSegment segment        =segments.get(0);
            List<TrackPoint> points     =segment.getTrackPoints();
            if (!points.isEmpty())
            {
                TrackPoint first        =points.get(0);
                TimeZoneLookup tzl      =TimeZoneLookup.getInstance();
                String timeZoneString   =tzl.getTimezone(first.getLatitude(), first.getLongitude());
                timeZone                =ZoneId.of(timeZoneString);
            }
            else
            {
                LOGGER.error("Track Segment does not contain points");
            }
        }        
    }
    
    /**
     * Replace the UTC timezone by the timezone where the track was recorded.
     * @param segments Segment list to process
     */
    private void replaceTimeZone(List<TrackSegment> segments)
    {
        // The timezone set to each point is UTC. Change it to actual timezone
        // This modifies the local time
        for(TrackSegment s : segments)
        {
            for(TrackPoint p : s.getTrackPoints())
            {
                p.setTimeZone(timeZone);
            }
        }
        
    }
    
    /**
     * Try to fill in some track information based on the data retrieved
     * @param track Track to process
     */
    private void fillInTrackInfo(Track track)
    {
        List<TrackSegment> segments =track.getSegmentList();
        int numOfSegments           =segments.size();
        
        TrackSession session        =track.getSession();
        
        if (numOfSegments>0 && timeZone!=null)
        {
            // Track start time
            int firstSegmentNumber      =0;
            TrackSegment firstSegment   =segments.get(firstSegmentNumber);
            List<TrackPoint> points     =firstSegment.getTrackPoints();
            if (!points.isEmpty())
            {
                TrackPoint first        =points.get(0);
                ZonedDateTime dateTime  =first.getDateTime();
                session.setStartTime(dateTime.withZoneSameInstant(timeZone));
            }
            else
            {
                LOGGER.error("Track Segment {} does not contain points", firstSegmentNumber);
            }
            // Track end time
            int lastSegmentNumber       =numOfSegments-1;
            TrackSegment lastSegment    =segments.get(lastSegmentNumber);
            points                      =lastSegment.getTrackPoints();
            if (!points.isEmpty())
            {
                TrackPoint first        =points.get(points.size()-1);
                ZonedDateTime dateTime  =first.getDateTime();
                session.setEndTime(dateTime.withZoneSameInstant(timeZone));
            }
            else
            {
                if (lastSegmentNumber!=firstSegmentNumber)
                {
                    LOGGER.error("Track Segment {} does not contain points", lastSegmentNumber);
                }
            }            
            replaceTimeZone(segments);
        }
    }
    

    
}
