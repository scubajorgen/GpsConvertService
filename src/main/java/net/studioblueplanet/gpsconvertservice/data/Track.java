/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package net.studioblueplanet.gpsconvertservice.data;


import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.format.DateTimeFormatter;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.time.ZoneOffset;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;

/**
 * This class represents a Track consisting of track segments (consisting of 
 * Track Points), waypoints or both. 
 * If the Track contains segments, each segment maintains 4 series of Track Points:
 * raw, raw compressed, smoothed, smoothed compressed. By means of setting 
 * the behaviour of the track, it behaves accordingly.
 * @author Jorgen
 */
@JsonInclude(Include.NON_NULL)
public class Track
{
    private static final Logger             LOGGER      = LogManager.getLogger(Track.class);

    private String                          description;            // Some description of the track
    
    @JsonIgnore
    private TrackSession                    session;                // Session information
    @JsonIgnore
    private TrackSegmentList                segments;               // The track segments with GPS data
    private String                          segmentSource;          // Source from which segments have been derived


    private boolean                         behaviourSmoothed;      // Indicates whether returned data is smoothed
    private boolean                         behaviourCompressed;    // Indicates whether returned data is compressed
    private List<Location>                  waypoints;              // List of waypoints
    
    private String                          deviceName;             // Device reference of the track
    private String                          fileName;               // File reference of the track
    
    // Info from device_info and file_id
    private String                          manufacturer;           // Manufacturer of the device
    private String                          product;                // Product
    private Long                            serialNumber;           // Serial numbner
    private String                          fileType;               // Type of file
    private String                          softwareVersion;        // Version of device software

    // Device Info
    @JsonIgnore
    private String                          deviceExternalHrBle;    // Device info external BLE HR
    @JsonIgnore
    private String                          deviceExternalHrAnt;    // Device info external BLE HR
    private String                          deviceBarometer;        // Device info barometer
    private String                          deviceGps;              // Device info GPS unit

    // Device Settings
    private Long                            timeOffset;             // s - offset from system time

    private final double                    smoothingAccuracy;      // Default GPS accuracy in m, to be used if accuracy value not present
    private double                          compressionMaxError;    // Compression maximum allowed error in m
    
    private int                             invalidCoordinates;     // Number of invalid coordinates removed from the raw data
    private int                             validCoordinates;       // Number of valid coordinates in the raw data
    
    /* ******************************************************************************************* *\
     * CONSTRUCTOR
    \* ******************************************************************************************* */
    /**
     * Constructor for a simple track.
     * @param deviceName Reference of the recording device
     * @param fileName Reference to the source file defining the Track
     * @param compressionMaxError Maximum allowed error in m when compressing 
     *        track; not used
     * @param smoothingAccuracy Assumed default value of GPS accuracy in m when 
     *        the GPS does not provide it; not used
     */
    public Track(String deviceName, String fileName, double compressionMaxError, double smoothingAccuracy)
    {
        segments                =new TrackSegmentList();
        waypoints               =new ArrayList<>();
        session                 =new TrackSession();
        this.deviceName         =deviceName;
        this.fileName           =fileName;
        this.compressionMaxError=compressionMaxError;
        this.smoothingAccuracy  =smoothingAccuracy;
        behaviourSmoothed       =false;
        behaviourCompressed     =false;
        description             ="Track";
    }

    /**
     * Empties the track.
     */
    public void clear()
    {
        segments.clear();
        waypoints.clear();
    }
   
    /**
     * Set the waypoints that were read from the locations.fit file. 
     * Only the waypoints that were recorded during the track are added 
     * to the track. Existing waypoints on the track will be removed
     * @param allWaypoints The waypoints read from the device
     */
    public void setTrackWaypoints(List<Location> allWaypoints)
    {
        waypoints.clear();
        addTrackWaypoints(allWaypoints);
    }
   
    /**
     * Adds a waypoint to the track
     * @param waypoint Waypoint to add
     */
    public void addWaypoint(Location waypoint)
    {
        waypoints.add(waypoint);
    }

    /**
     * Add the waypoints that were read from the locations.fit file. 
     * Only the waypoints that were recorded during the track are added 
     * to the track.
     * @param allWaypoints The waypoints read from the device
     */
    public void addTrackWaypoints(List<Location> allWaypoints)
    {
        ZonedDateTime           dateTime;
        
        for (Location waypoint : allWaypoints)
        {
            dateTime=waypoint.getDateTime();
            if (dateTime==null)
            {
                LocalDateTime localDateTime =waypoint.getLocalDateTime();
                if (localDateTime!=null)
                {
                    ZoneId zone             =session.getStartTime().getZone();
                    dateTime                =ZonedDateTime.ofInstant(localDateTime, ZoneOffset.ofTotalSeconds(timeOffset.intValue()), zone);
                }
            }
            
            if (segments.isDatetimeInSegment(dateTime))
            {
                // Now we have assigned the waypoint to this track, 
                // we can set the zoned date time using the timezone of the track
                waypoint.setDateTime(dateTime);
                waypoints.add(waypoint);                
            }
        }
    }

    /**
     * This method parses the list of found TrackPoints and tries to add
     * each point to a segment.
     * @param points Points to add to the segments
     */
    public void addTrackpointsToSegments(List<TrackPoint> points)
    {
        for(TrackPoint p:points)
        {
            boolean found=segments.addTrackPointToSegment(p);
            if (!found)
            {
                LOGGER.error(String.format("No segment found to add trackpoint @%s} [%7.4f, %7.4f] to", 
                             p.getDateTime().toString(), p.getLatitude(), p.getLongitude()));
            }            
        }
    }

    /**
     * Returns the array list with track points belonging to indicated segment
     * @param segment The segment to request the track points for
     * @return The array list with track points
     */
    @JsonIgnore
    public List<TrackPoint> getTrackPoints(int segment)
    {
        List<TrackPoint> points;
        if (segment>=0 && segment<segments.size())
        {
            points=segments.get(segment).getTrackPoints();
        }
        else
        {
            LOGGER.error("Illegal segment number {} while requesting trackpoints", segment);
            points=null;
        }
        return points;
    }

    /**
     * Get the list of track segments
     * @return List of TrackSegments
     */
    public List<TrackSegment> getSegmentList()
    {
        return segments.getSegments();
    }

    /**
     * Create and apend a new segment to the track
     * @return The newly created segment 
     */
    public TrackSegment appendTrackSegment()
    {
        TrackSegment segment;
        segment=new TrackSegment();
        segments.add(segment);
        return segment;
    }
    
    /**
     * Return some info about this track
     * @return The info
     */
    @JsonIgnore
    public String getTrackInfo()
    {
        int             noOfSegments;
        TrackSegment    segment;
        
        noOfSegments    =segments.size();
        
        String sport    =session.getSport();
        String subSport =session.getSubSport();
        String info     ="Track ";
        if (sport!=null)
        {
            info+="("+sport;
            if (subSport!=null)
            {
                info+=" - "+subSport;
            }
            info+=") ";
        }
        info+="with "+this.segments.size()+" segments (";
        for (int i=0; i<noOfSegments; i++)
        {
            segment=segments.get(i);
            info+=segment.getNumberOfTrackPoints();
            if (i<noOfSegments-1)
            {
                info+=", ";
            }
        }
        info+=" points)";
        info+=" and "+waypoints.size()+" waypoints";
        return info;
    }

    /**
     * Return some info about this track
     * @return The info
     */
    @JsonIgnore
    public String getTrackInfo2()
    {
        String sport    =session.getSport();
        String subSport =session.getSubSport();
        String info     ="Activity: ";
        if (sport!=null)
        {
            info+=sport;
            if (subSport!=null)
            {
                info+=" - "+subSport;
            }
        }
        else
        {
            info+=" unknown";
        }
        if (behaviourSmoothed)
        {
            info+=" (smoothed)";
        }
        
        int points  =segments.getSegments().stream()
                             .map(seg -> seg.getNumberOfTrackPointsUncompressed())
                             .mapToInt(Integer::valueOf)
                             .sum();
        int cpoints =segments.getSegments().stream()
                             .map(seg -> seg.getNumberOfTrackPointsCompressed())
                             .mapToInt(Integer::valueOf)
                             .sum();
        int percentage=0;
        if (points>0)
        {
            percentage=(cpoints*100/points);
        }
        info+="\nSegments: "+this.segments.size()+" (based on "+segmentSource+"), points: "+points+
              ", compressed: "+cpoints+" ("+
               percentage+"%), waypoints: "+waypoints.size();
        
        if (invalidCoordinates+validCoordinates>0)
        {
            percentage=100*invalidCoordinates/(invalidCoordinates+validCoordinates);
        }
        else
        {
            percentage=0;
        }
        
        info+="\nValid points: "+validCoordinates+", invalid points: "+invalidCoordinates+
              " ("+percentage+"%, omitted)";
        info+="\nDevice: "+this.deviceName+", sw: "+this.softwareVersion;
        if (deviceExternalHrBle!=null)
        {
            info+=" with external HR sensor: "+deviceExternalHrBle;
        }
        else if (deviceExternalHrAnt!=null)
        {
            info+=" with external HR sensor: "+deviceExternalHrAnt;
        }

        return info;
    }

    /* ******************************************************************************************* *\
     * TRACK COMPRESSING AND SMOOTHING
    \* ******************************************************************************************* */
    /**
     * This method sets the behaviour of the track. Both parameters may be set.
     * @param smoothed The track is smoothed
     * @param compressed The track is compressed
     */
    public void setBehaviour(boolean smoothed, boolean compressed)
    {
        behaviourSmoothed   =smoothed;
        behaviourCompressed =compressed;
        segments.setBehaviour(smoothed, compressed);
    }
    
    /* ******************************************************************************************* *\
     * DELEGATED GETTERS
    \* ******************************************************************************************* */
    
    /**
     * Returns the elapsed time in seconds
     * @return Elapsed time in seconds
     */
    @JsonProperty("garmin_duration_s")
    public Long getElapsedTime()
    {
        return session.getElapsedTime();
    }

    @JsonProperty("garmin_timedduration_s")
    public Long getTimedTime()
    {
        return session.getTimedTime();
    }

    @JsonProperty("start_lat")
    public Double getStartLat()
    {
        return session.getStartLat();
    }

    @JsonProperty("start_lon")
    public Double getStartLon()
    {
        return session.getStartLon();
    }

    @JsonProperty("garmin_distance_m")
    public Double getDistance()
    {
        return session.getDistance();
    }

    @JsonProperty("ave_speed_kmh")
    public Double getAverageSpeed()
    {
        return session.getAverageSpeed();
    }

    @JsonProperty("max_speed_kmh")
    public Double getMaxSpeed()
    {
        return session.getMaxSpeed();
    }

    @JsonProperty("ascent_m")
    public Integer getAscent()
    {
        return session.getAscent();
    }

    @JsonProperty("descent_m")
    public Integer getDescent()
    {
        return session.getDescent();
    }
    
    @JsonProperty("sport")
    public String getSport()
    {
        return session.getSport();
    }
    
    @JsonProperty("subsport")
    public String getSubSport()
    {
        return session.getSubSport();
    }
    
    @JsonProperty("activity")
    public String getSportDescription()
    {
        String desc;
        String sport    =session.getSport();
        String subSport =session.getSubSport();
        if (sport!=null && subSport!=null)
        {
            desc=sport+" - "+subSport;
        }
        else
        {
            desc=null;
        }
        return desc;
    }
    
    @JsonProperty("min_temperature")
    public Integer getMinTemperature()
    {
        return session.getMinTemperature();
    }

    @JsonProperty("max_temperature")
    public Integer getMaxTemperature()
    {
        return session.getMaxTemperature();
    }

    @JsonProperty("avg_temperature")
    public Integer getAvgTemperature()
    {
        return session.getAvgTemperature();
    }
    
    @JsonProperty("max_heartrate")
    public Integer getMaxHeartRate()
    {
        return session.getMaxHeartRate();
    }

    @JsonProperty("avg_heartrate")
    public Integer getAvgHeartRate()
    {
        return session.getAvgHeartRate();
    }

    @JsonProperty("min_resprate")
    public Double getMinRespirationRate()
    {
        return session.getMinRespirationRate();
    }

    @JsonProperty("max_resprate")
    public Double getMaxRespirationRate()
    {
        return session.getMaxRespirationRate();
    }

    @JsonProperty("avg_resprate")
    public Double getAvgRespirationRate()
    {
        return session.getAvgRespirationRate();
    }
    
    @JsonProperty("max_cadence")
    public Integer getMaxCadence()
    {
        return session.getMaxCadence();
    }

    @JsonProperty("avg_cadence")
    public Integer getAvgCadence()
    {
        return session.getAvgCadence();
    }

    @JsonProperty("max_power")
    public Integer getMaxPower()
    {
        return session.getMaxPower();
    }

    @JsonProperty("avg_power")
    public Integer getAvgPower()
    {
        return session.getAvgPower();
    }
    
    @JsonProperty("avg_stroke_distance")
    public Double getAvgStrokeDistance()
    {
        return session.getAvgStrokeDistance();
    }
    
    @JsonProperty("total_cycles")
    public Integer getTotalCycles()
    {
        return session.getTotalCycles();
    }

    @JsonProperty("garmin_aerobic")
    public Double getTotalAerobicTrainingEffect()
    {
        return session.getTotalAerobicTrainingEffect();
    }
    
    @JsonProperty("garmin_anaerobic")
    public Double getTotalAnaerobicTrainingEffect()
    {
        return session.getTotalAnaerobicTrainingEffect();
    }
    
    @JsonProperty("garmin_excerciseload")
    public Double getExerciseLoad()
    {
        return session.getExerciseLoad();
    }

    @JsonProperty("garmin_grit_kgrit")
    public Double getGrit()
    {
        return session.getGrit();
    }

    @JsonProperty("garmin_flow")
    public Double getFlow()
    {
        return session.getFlow();
    }

    @JsonProperty("calories_cal")
    public Double getCalories()
    {
        return session.getCalories();
    }

    @JsonProperty("garmin_jumpcount")
    public Integer getJumpCount()
    {
        return session.getJumpCount();
    }

    @JsonProperty("mode")
    public String getMode()
    {
        return session.getMode();
    }
    
    @JsonProperty("date")
    public ZonedDateTime getStartTime()
    {
        return session.getStartTime();
    }

    @JsonProperty("end_datetime")
    public ZonedDateTime getEndTime()
    {
        return session.getEndTime();
    }

    @JsonProperty("start_date")
    public String getStartDate()
    {
        return session.getStartTime().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
    }
    
    /* ******************************************************************************************* *\
     * DEFAULT GETTERS AND SETTERS
    \* ******************************************************************************************* */

    @JsonProperty("smoothing")
    public boolean isBehaviourSmoothed()
    {
        return behaviourSmoothed;
    }

    public void setBehaviourSmoothed(boolean behaviourSmoothed)
    {
        this.behaviourSmoothed = behaviourSmoothed;
    }

    @JsonProperty("compression")
    public boolean isBehaviourCompressed()
    {
        return behaviourCompressed;
    }

    public void setBehaviourCompressed(boolean behaviourCompressed)
    {
        this.behaviourCompressed = behaviourCompressed;
    }

    public TrackSession getSession()
    {
        return session;
    }

    public void setSession(TrackSession session)
    {
        this.session = session;
    }

    public TrackSegmentList getSegments()
    {
        return segments;
    }

    public void setSegments(TrackSegmentList segments)
    {
        this.segments = segments;
    }

    public List<Location> getWaypoints()
    {
        return waypoints;
    }

    public void setWaypoints(List<Location> waypoints)
    {
        this.waypoints = waypoints;
    }

    public String getFileName()
    {
        return fileName;
    }

    public void setFileName(String fileName)
    {
        this.fileName = fileName;
    }

    public String getDeviceName()
    {
        return deviceName;
    }

    public void setDeviceName(String deviceName)
    {
        this.deviceName = deviceName;
    }

    public String getManufacturer()
    {
        return manufacturer;
    }

    public void setManufacturer(String manufacturer)
    {
        this.manufacturer = manufacturer;
    }

    public String getProduct()
    {
        return product;
    }

    public void setProduct(String product)
    {
        this.product = product;
    }

    public Long getSerialNumber()
    {
        return serialNumber;
    }

    public void setSerialNumber(Long serialNumber)
    {
        this.serialNumber = serialNumber;
    }

    public String getFileType()
    {
        return fileType;
    }

    public void setFileType(String fileType)
    {
        this.fileType = fileType;
    }

    public String getSoftwareVersion()
    {
        return softwareVersion;
    }

    public void setSoftwareVersion(String softwareVersion)
    {
        this.softwareVersion = softwareVersion;
    }

    public Long getTimeOffset()
    {
        return timeOffset;
    }

    public void setTimeOffset(Long timeOffset)
    {
        this.timeOffset = timeOffset;
    }

    public String getDeviceExternalHrBle()
    {
        return deviceExternalHrBle;
    }

    public void setDeviceExternalHrBle(String deviceExternalHrBle)
    {
        this.deviceExternalHrBle = deviceExternalHrBle;
    }

    public String getDeviceExternalHrAnt()
    {
        return deviceExternalHrAnt;
    }

    public String getDeviceExternalHr()
    {
        String returnValue=null;
        if (deviceExternalHrBle!=null)
        {
            returnValue=deviceExternalHrBle;
        }
        else if (deviceExternalHrAnt!=null)
        {
            returnValue=deviceExternalHrAnt;
        }
        return returnValue;
    }

    public void setDeviceExternalHrAnt(String deviceExternalHrAnt)
    {
        this.deviceExternalHrAnt = deviceExternalHrAnt;
    }

    public String getDeviceBarometer()
    {
        return deviceBarometer;
    }

    public void setDeviceBarometer(String deviceBarometer)
    {
        this.deviceBarometer = deviceBarometer;
    }

    public String getDeviceGps()
    {
        return deviceGps;
    }

    public void setDeviceGps(String deviceGps)
    {
        this.deviceGps = deviceGps;
    }

    public double getCompressionMaxError()
    {
        return compressionMaxError;
    }

    public void setCompressionMaxError(double compressionMaxError)
    {
        this.compressionMaxError = compressionMaxError;
    }

    public int getInvalidCoordinates()
    {
        return invalidCoordinates;
    }

    public void setInvalidCoordinates(int invalidCoordinates)
    {
        this.invalidCoordinates = invalidCoordinates;
    }

    public int getValidCoordinates()
    {
        return validCoordinates;
    }

    public void setValidCoordinates(int validCoordinates)
    {
        this.validCoordinates = validCoordinates;
    }

    public String getSegmentSource()
    {
        return segmentSource;
    }

    public void setSegmentSource(String segmentSource)
    {
        this.segmentSource = segmentSource;
    }

    public String getDescription()
    {
        return description;
    }

    public void setDescription(String description)
    {
        this.description = description;
    }
}
