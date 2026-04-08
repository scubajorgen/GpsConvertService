/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package net.studioblueplanet.gpsconvertservice.converter;

import java.io.ByteArrayInputStream;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.studioblueplanet.fitreader.FitReader;
import net.studioblueplanet.fitreader.FitMessageRepository;
import net.studioblueplanet.fitreader.FitMessage;
import net.studioblueplanet.gpsconvertservice.data.Location;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Waypoint converter; converts the FIT Locations file into a list of Locations
 * @author jorgen
 */
public class ConverterWaypointsFit implements ConverterWaypoints
{
    private static final Logger         LOGGER = LogManager.getLogger(ConverterWaypointsFit.class);
    private LocalDateTime               estimatedEndOfFileTime;
    /**
     * Main function: converts a FIT file represented by data into a list
     * of Waypoints
     * @param data  Data to convert
     * @return List of waypoints
     */
    @Override
    public List<Location> convert(byte[] data)
    {
        List<Location> waypoints=new ArrayList<>();

        double                  lat;
        double                  lon;
        double                  ele;
        ZonedDateTime           dateTime;
        LocalDateTime           localDateTime;
        String                  dateTimeString;
        int                     symbol;
        String                  name;
        String                  description;
        int                     i;
        int                     size;

        FitReader reader                =FitReader.getInstance();
        FitMessageRepository repository =reader.readInputStream(new ByteArrayInputStream(data), false);

        FitMessage fitRcrd              =repository.getFitMessage("location");
        if (fitRcrd!=null)
        {
            size=fitRcrd.getNumberOfRecords();
            i=0;
            while (i<size)
            {
                name            =fitRcrd.getStringValue(i, "name");
                
                // Get the day time. In some Garmins it is present in the 'timestamp'
                // field. The Fenix however does not fill in this field. The Fenix
                // puts the *local* time in the name of name of the waypoint.
                // Complicating factor is that we don't know the timezone and the
                // year is not filled in...
                // So we try to derive the normal (zoned) dateTime and 
                // the local dateTime
                // from the name. Of course, the normal dateTime prevails if both
                // are available
                dateTime        =getDateTime(fitRcrd, i);
                localDateTime   =guessLocalDateTime(name);
                
                
                if (fitRcrd.hasField("description"))
                {
                    description =fitRcrd.getStringValue(i, "description");
                }
                else
                {
                    description=null;
                }
                lat         =fitRcrd.getLatLonValue(i, "position_lat");
                lon         =fitRcrd.getLatLonValue(i, "position_long");
                ele         =fitRcrd.getScaledValue(i, "altitude");
                symbol      =(int)fitRcrd.getIntValue(i, "symbol");
                String symbolStr="";
                if (symbol!=0xffff)
                {
                    symbolStr=String.valueOf(symbol);
                }
                waypoints.add(new Location(name, description, localDateTime, dateTime, lat, lon, ele, symbolStr));


                if (dateTime!=null)
                {
                    dateTimeString=dateTime.toString();
                }
                else
                {
                    dateTimeString="";
                }
                LOGGER.debug("Waypoint {}: {} ({}) {} ({},{}) symbol {} alt {}", 
                             fitRcrd.getIntValue(i, "message_index"), name, description, dateTimeString, lat, lon, symbol, ele
                                 );
                i++;
            }        
        }  
        return waypoints;
    }

    /**
     * The data, especially the Fenix 7 data, does not include timestamps.
     * Therefore we pass an estimate of the end time of the file.
     * You can use the end time of the track we like to process, assuming
     * the track ended at the same time as the waypoints storage
     * @param estimatedEndOfFileTime Estimated datetime of the end of the file, UTC 
     * @param timeOffset Time offset between UTC and local timezone
     */
    public void setEstimatedEndOfFileTime(ZonedDateTime estimatedEndOfFileTime, long timeOffset)
    {
        this.estimatedEndOfFileTime=estimatedEndOfFileTime.plusSeconds(timeOffset).toLocalDateTime();
    }
    
    /**
     * Returns the timestamp of the waypoint, it it is present. Otherwise null
     * is returned
     * @param record The FitMessage to use
     * @param index Index of the data record
     * @param name Name of the Location
     * @return 
     */
    private ZonedDateTime getDateTime(FitMessage record, int index)
    {
        ZonedDateTime   dateTime;
        long            dateTimeLong;

        dateTimeLong=record.getIntValue(index, "timestamp");
        if (dateTimeLong!=0xFFFFFFFFL)
        {
            dateTime    =record.getTimeValue(index, "timestamp");
        }
        else
        {
            dateTime=null;
        }             
        return dateTime;
    }

    /**
     * Extracts the local datetime of the waypoint, assuming the Fenix. 
     * In some Garmins it is filled in in the timestamp field of the waypoint. 
     * In the Fenix however the date time is not filled in in the timestamp field. 
     * However, the local date time is by default used as name, e.g. "Apr 09 9:23".
     * The issue here is that we do not know the timezone of this local date time.
     * If the timestamp is not found, a try is made to extract it from the name
     * as second best.
     * @param record The FitMessage to use
     * @param index Index of the data record
     * @param name Name of the Location
     * @return 
     */
    private LocalDateTime guessLocalDateTime(String name)
    {
        Pattern pattern                 =Pattern.compile("^([A-Z][a-z]{2}) (\\d{2}) (\\d{2}):{0,1}(\\d{2})$");
        Matcher matcher                 =pattern.matcher(name);
        LocalDateTime wptTime           =null;
        LocalDateTime fileTime          =null;

        if (matcher.find())
        {
            // Second best:
            // Create dateTime from the name assuming year is current year
            // We also assume default time zone
            fileTime                    =LocalDateTime.now();

            // Best: 
            // If we have an indication of the end time of the file, we use this
            if (estimatedEndOfFileTime!=null)
            {
                fileTime                =estimatedEndOfFileTime;
            }
            int year                    =fileTime.getYear();
            wptTime                     =LocalDateTime.parse(String.valueOf(year)+" "+
                                                 matcher.group(1)+" "+matcher.group(2)+" "+matcher.group(3)+":"+matcher.group(4), 
                                                 DateTimeFormatter.ofPattern("yyyy LLL dd HH:mm", Locale.US));

            // If it appears that now is before the dateTime, the assumption was not correct; 
            // best we can do is assume it was from previous year
            if (fileTime.isBefore(wptTime))
            {
                wptTime=wptTime.minusYears(1);
            }
        }
        return wptTime;
    }
}
