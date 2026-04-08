/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package net.studioblueplanet.gpsconvertservice.data;

import java.time.Duration;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * This class represents the list of TrackSegments within a track. Apart 
 * from the TrackPoints it contains some methods for management of the 
 * TrackSegments.
 * @author jorgen
 */
public class TrackSegmentList
{
    private static final Logger             LOGGER      = LogManager.getLogger(TrackSegmentList.class);
    private final List<TrackSegment>        segments;   
    
    /**
     * Constructor. Constructs an empty segment list 
     */
    public TrackSegmentList()
    {
        segments        =new ArrayList<>();
    }
    
    /**
     * Indicates whether the list of segments is empty.
     * @return True if empty, false if not
     */
    public boolean isEmpty()
    {
        return segments.isEmpty();
    }

    /**
     * This method sets the behaviour of the track. Both parameters may be set.
     * @param smoothed The track is smoothed
     * @param compressed The track is compressed
     */
    public void setBehaviour(boolean smoothed, boolean compressed)
    {
        for (TrackSegment segment : segments)
        {
            segment.setBehaviour(smoothed, compressed);
        }
    }

    
    /**
     * Adds a TrackPoint to the adequate segment, based on the datetime of 
     * the point
     * @param point TrackPoint to add
     * @return True if succeeded, false if not
     */
    public boolean addTrackPointToSegment(TrackPoint point)
    {
        boolean found           =false;
        ZonedDateTime dateTime  =point.getDateTime();
        for (int j=0; j<segments.size() && !found; j++)
        {
            TrackSegment segment=segments.get(j);
            if (segment.isInSegment(dateTime))
            {
                segment.addTrackPoint(point);
                found=true;
            }
        }
        return found;
    }
    
    /**
     * This method checks of the given dateTime is in one of the segments.
     * @param dateTime Zoned datetimestamp
     * @return True if the dateTime is in one of the segments, false if not
     */
    public boolean isDatetimeInSegment(ZonedDateTime dateTime)
    {
        boolean found=false;
        for (int j=0; j<segments.size() && !found; j++)
        {
            // If the date time stamp is in the range of the segment,
            // add this waypoint to the track and don't look any further
            TrackSegment segment=segments.get(j);
            if (segment.isInSegment(dateTime))
            {
                found=true;
            }
        }      
        return found;
    }
    
    /**
     * Returns the number of TrackSegments in this list
     * @return The number of TrackSegments.
     */
    public int size()
    {
        return segments.size();
    }
    
    /**
     * Return the TrackSegment indicated by the given index. 
     * @param index Index in the list. Must be larger or equal to 0 and 
     *              smaller than size()
     * @return The TrackSegment
     * @throws IndexOutOfBoundsException if index invalid.
     */
    public TrackSegment get(int index)
    {
        return segments.get(index);
    }
    
    /**
     * Adds given TrackSegment to the list
     * @param segment TrackSegment to add
     */
    public void add(TrackSegment segment)
    {
        segments.add(segment);
    }
    
    /**
     * Returns the TrackSegments as list
     * @return The List with TrackSegments
     */
    public List<TrackSegment> getSegments()
    {
        return segments;
    }
    
    /**
     * Sort the segments on start DateTime
     */
    public void sortSegments()
    {
        segments.forEach((segment) ->
        {
            segment.sortOnDateTime();
        });     
    }
    
    /**
     * Smoothes each of the TrackSegments in this list
     */
    public void smoothSegments()
    {
        segments.forEach((segment) ->
        {
            segment.smooth();
        });        
    }
    
    /**
     * Compresses the TrackSegments in the list based on the maximum allowed
     * error.
     * @param maxError Maximum allowed error in meter. 
     */
    public void compressTrackSegments(double maxError)
    {
        segments.forEach((segment) ->
        {
            segment.compress(maxError);
        });        
    }
    
    /**
     * Clears the list of TrackSegmens
     */
    public void clear()
    {
        segments.clear();
    }
    
    /**
     * Returns the total number of logged seconds, i.e. the sum
     * over the segments
     * @return The timed time in seconds.
     */
    public long getTimedTime()
    {
        long timedTime=0;
        for (TrackSegment s:segments)
        {
            ZonedDateTime start =s.getStartTime();
            ZonedDateTime end   =s.getEndTime();
            
            timedTime+=Duration.between(start, end).getSeconds();
        }
        return timedTime;
    }
}
