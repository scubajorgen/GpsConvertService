/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package net.studioblueplanet.gpsconvertservice.controller;

import java.util.List;
import net.studioblueplanet.gpsconvertservice.data.Location;
import net.studioblueplanet.gpsconvertservice.data.Track;
import net.studioblueplanet.gpsconvertservice.data.TrackSegment;
import net.studioblueplanet.gpsconvertservice.data.TrackSegmentList;
import net.studioblueplanet.gpsconvertservice.converter.ConverterTrack;
import net.studioblueplanet.gpsconvertservice.converter.ConverterTrackFit;
import net.studioblueplanet.gpsconvertservice.converter.ConverterTrackOzi;
import net.studioblueplanet.gpsconvertservice.converter.ConverterWaypoints;
import net.studioblueplanet.gpsconvertservice.converter.ConverterWaypointsFit;
import net.studioblueplanet.gpsconvertservice.converter.ConverterWaypointsGpx;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * This controller defines the Rest endpoint
 * @author jorgen
 */
@RestController
public class GpsConverterController
{
    private static final Logger LOGGER = LoggerFactory.getLogger(GpsConverterController.class);

    /**
     * Constructor
     */
    public GpsConverterController()
    {
        LOGGER.info("Starting Controller");
    }

    /**
     * The Service
     * @param payload Payload defining the data and metadata for the conversion
     * @return The converted track, including the waypoints for which the timestamp
     *         corresponds to the time of the track or activity
     */
    @PostMapping(consumes = "application/json", path="/track")
    public Track convertTrack(@RequestBody Payload payload) 
    {
        LOGGER.info("Calling convertTrack service");
        LOGGER.info("Payload {}", payload);
     
        Track               track           =null;
        List<Location>      wpts            =null;
        ConverterTrack      convTrack       =null;
        ConverterWaypoints  convWpts        =null;
        
        if ("fit".equals(payload.getTrackType()))
        {
            convTrack                       =new ConverterTrackFit();
        }
        else if ("ozi".equals(payload.getTrackType()))
        {
            convTrack                       =new ConverterTrackOzi();
        }
        else
        {
            LOGGER.error("Unsupported track data type");
        }
        
        if (convTrack!=null)
        {
            byte[] data                     =payload.getDecodedTrackData();
            Double compressionMaxErr        =payload.getCompressionMaxError();
            if (compressionMaxErr!=null)
            {
                convTrack.setCompressionMaxError(compressionMaxErr);
            }
            Double smoothingAccuracy        =payload.getSmoothingAccuracy();
            if (smoothingAccuracy!=null)
            {
                convTrack.setSmoothingAccuracy(smoothingAccuracy);
            }

            String deviceRef                =payload.getDeviceReference();
            String fileRef                  =payload.getFileReference();
            track                           =convTrack.convert(deviceRef, fileRef, data);
            Boolean smooth                  =payload.getSmoothingEnabled();
            Boolean compress                =payload.getSmoothingEnabled();
            track.setBehaviour(smooth, compress);

            if ("fit".equals(payload.getWaypointsType()))
            {
                ConverterWaypointsFit c     =new ConverterWaypointsFit();
                // Get the end time of the track; use end time of last segment
                // since track endtime sometimes is not reliable
                TrackSegmentList segments   =track.getSegments();
                TrackSegment last           =segments.get(segments.size()-1);
                c.setEstimatedEndOfFileTime(last.getEndTime(), track.getTimeOffset());
                convWpts                    =c;
            }
            else if ("gpx".equals(payload.getWaypointsType()))
            {
                convWpts                    =new ConverterWaypointsGpx();
            }
            else
            {
                LOGGER.error("Unsupported waypoints data type");
            }
            if (convWpts!=null)
            {
                data                            =payload.getDecodedWaypointsData();
                wpts                            =convWpts.convert(data);
                track.addTrackWaypoints(wpts);
            }
            // TO DO: make waypoints optional

        }
        return track;
    }
}
