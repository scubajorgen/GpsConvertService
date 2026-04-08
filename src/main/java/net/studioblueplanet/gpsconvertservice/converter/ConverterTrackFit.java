/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package net.studioblueplanet.gpsconvertservice.converter;


import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.time.Duration;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import net.studioblueplanet.fitreader.FitReader;
import net.studioblueplanet.fitreader.FitMessage;
import net.studioblueplanet.fitreader.FitMessageRepository;
import net.studioblueplanet.fitreader.FitGlobalProfile;
import net.studioblueplanet.gpsconvertservice.data.Track;
import net.studioblueplanet.gpsconvertservice.data.TrackPoint;
import net.studioblueplanet.gpsconvertservice.data.TrackPoint.TrackPointBuilder;
import net.studioblueplanet.gpsconvertservice.data.TrackSegment;
import net.studioblueplanet.gpsconvertservice.data.TrackSession;
import static net.studioblueplanet.gpsconvertservice.generics.Constants.CM_PER_M;
import static net.studioblueplanet.gpsconvertservice.generics.Constants.HEIGHT_MOUNT_EVEREST;
import static net.studioblueplanet.gpsconvertservice.generics.Constants.KMH_PER_MS;
import static net.studioblueplanet.gpsconvertservice.generics.Constants.MS_PER_S;
import net.studioblueplanet.gpsconvertservice.generics.Toolbox;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Track converter, converts FIT file to Track instance
 * @author jorgen
 */
public class ConverterTrackFit extends ConverterTrack
{
    private static final long               MAX_TIMEDTIME_DEVIATION =5L;
    private static final long               SECONDS_BETWEEN_SEGMENTS=60L;
    private static final int                TIMEREVENT              =0;
    private static final int                TIMEREVENT_TIMERSTARTED =0;
    private static final int                TIMEREVENT_TIMERSTOPPED =4;
    
    private static final String             MESSAGES_LAP                    ="lap";
    private static final String             MESSAGES_RECORD                 ="record";
    private static final String             MESSAGES_SESSION                ="session";
    private static final String             MESSAGES_EVENT                  ="event";
   
    private static final String             MESSAGETAG_MANUFACTURER         ="manufacturer";
    private static final String             MESSAGETAG_PRODUCT              ="product";
    private static final String             MESSAGETAG_GARMINPRODUCT        ="garmin_product";
    private static final String             MESSAGETAG_SERIALNO             ="serial_number";
    private static final String             MESSAGETAG_SWVERSION            ="software_version";
    private static final String             MESSAGETAG_TYPE                 ="type";
    private static final String             MESSAGETAG_FILE                 ="file";
    private static final String             MESSAGETAG_FILEID               ="file_id";
    private static final String             MESSAGETAG_DEVICESETTINGS       ="device_settings";
    private static final String             MESSAGETAG_TIMEOFFSET           ="time_offset";
    private static final String             MESSAGETAG_DEVICEINFO           ="device_info";
    private static final String             MESSAGETAG_DEVICETYPE           ="device_type";
    private static final String             MESSAGETAG_DEVICEINDEX          ="device_index";
    private static final String             MESSAGETAG_MESSAGEINDEX         ="message_index";
    private static final String             MESSAGETAG_SOURCETYPE           ="source_type";
    private static final String             MESSAGETAG_LOCALDEVTYPE         ="local_device_type";
    private static final String             MESSAGETAG_BLEDEVICETYPE        ="ble_device_type";
    private static final String             MESSAGETAG_ANTDEVICETYPE        ="antplus_device_type";
    private static final String             MESSAGETAG_EVENT                ="event";
    private static final String             MESSAGETAG_EVENTTYPE            ="event_type";
    private static final String             MESSAGETAG_TIMESTAMP            ="timestamp";
    private static final String             MESSAGETAG_BATTERYSTATUS        ="battery_status";
    private static final String             MESSAGETAG_BATTERYLEVEL         ="battery_level";
    private static final String             MESSAGETAG_BATTERYVOLTAGE       ="battery_voltage";
    private static final String             MESSAGETAG_CUMOPERATINGTIME     ="cum_operating_time";
    private static final String             MESSAGETAG_SENSORPOSITION       ="sensor_position";
    private static final String             MESSAGETAG_BODYLOCATION         ="body_location";
    private static final String             MESSAGETAG_ANTNETWORK           ="ant_network";
    private static final String             MESSAGETAG_STARTTIME            ="start_time";
    private static final String             MESSAGETAG_ELAPSEDTIME          ="total_elapsed_time";
    private static final String             MESSAGETAG_POSITIONLAT          ="position_lat";
    private static final String             MESSAGETAG_POSITIONLONG         ="position_long";
    private static final String             MESSAGETAG_ENHALTITUDE          ="enhanced_altitude";
    private static final String             MESSAGETAG_CORRALTITUDE         ="corrected_altitude";
    private static final String             MESSAGETAG_TEMPERATURE          ="temperature";
    private static final String             MESSAGETAG_ENHSPEED             ="enhanced_speed";
    private static final String             MESSAGETAG_SPEED                ="speed";
    private static final String             MESSAGETAG_DISTANCE             ="distance";
    private static final String             MESSAGETAG_HEARTRATE            ="heart_rate";
    private static final String             MESSAGETAG_ENHRESPRATE          ="enhanced_respiration_rate";
    private static final String             MESSAGETAG_STAMINA              ="stamina";
    private static final String             MESSAGETAG_STAMINAPOTENTIAL     ="stamina_potential";
    private static final String             MESSAGETAG_GPSACCURACY          ="gps_accuracy";
    private static final String             MESSAGETAG_NOTFOUND143          ="not found 143";
    private static final String             MESSAGETAG_TOTTIMERTIME         ="total_timer_time";
    private static final String             MESSAGETAG_STARTPOSITIONLAT     ="start_position_lat";
    private static final String             MESSAGETAG_STARTPOSITIONLONG    ="start_position_long";
    private static final String             MESSAGETAG_TOTALDISTANCE        ="total_distance";
    private static final String             MESSAGETAG_ENHAVGSPEED          ="enhanced_avg_speed";
    private static final String             MESSAGETAG_AVGSPEED             ="avg_speed";
    private static final String             MESSAGETAG_ENHMAXSPEED          ="enhanced_max_speed";
    private static final String             MESSAGETAG_MAXSPEED             ="max_speed";
    private static final String             MESSAGETAG_TOTALGRIT            ="total_grit";
    private static final String             MESSAGETAG_AVGFLOW              ="avg_flow";
    private static final String             MESSAGETAG_JUMPCOUNT            ="jump_count";
    private static final String             MESSAGETAG_TOTALCALORIES        ="total_calories";
    private static final String             MESSAGETAG_TOTALASCENT          ="total_ascent";
    private static final String             MESSAGETAG_TOTALDESCENT         ="total_descent";
    private static final String             MESSAGETAG_MODE                 ="mode";
    private static final String             MESSAGETAG_MINTEMPERATURE       ="min_temperature";
    private static final String             MESSAGETAG_AVGTEMPERATURE       ="avg_temperature";
    private static final String             MESSAGETAG_MAXTEMPERATURE       ="max_temperature";
    private static final String             MESSAGETAG_AVGHEARTRATE         ="avg_heart_rate";
    private static final String             MESSAGETAG_MAXHEARTRATE         ="max_heart_rate";
    private static final String             MESSAGETAG_ENHMINRESPRATE       ="enhanced_min_respiration_rate";
    private static final String             MESSAGETAG_ENHAVGRESPRATE       ="enhanced_avg_respiration_rate";
    private static final String             MESSAGETAG_ENHMAXRESPRATE       ="enhanced_max_respiration_rate";
    private static final String             MESSAGETAG_AVGCADENCE           ="avg_cadence";
    private static final String             MESSAGETAG_MAXCADENCE           ="max_cadence";
    private static final String             MESSAGETAG_AVGPOWER             ="avg_power";
    private static final String             MESSAGETAG_MAXPOWER             ="max_power";
    private static final String             MESSAGETAG_AVGSTROKEDISTANCE    ="avg_stroke_distance";
    private static final String             MESSAGETAG_TOTALCYCLES          ="total_cycles";
    private static final String             MESSAGETAG_TOTALAERTRAINING     ="total_training_effect";
    private static final String             MESSAGETAG_TOTALANAERTRAINING   ="total_anaerobic_training_effect";
    private static final String             MESSAGETAG_TRAININGLOAD         ="training_load_peak";
    private static final String             MESSAGETAG_SPORT                ="sport";
    private static final String             MESSAGETAG_SUBSPORT             ="sub_sport";

    
    private static final Logger             LOGGER                          = LogManager.getLogger(ConverterTrackFit.class);

    private FitMessageRepository            repository;
    private List<FitMessage>                lapMessages;
    private List<FitMessage>                sessionMessages;
    private List<FitMessage>                eventMessages;
    private List<FitMessage>                trackMessages;    
    
    private boolean                         isCourse;
    private TrackSession                    session;

    
    /**
     * Constructor
     */
    public ConverterTrackFit()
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
    public Track convert(String deviceReference, String fileReference, byte[] data)
    {
        Track track=new Track(deviceReference, fileReference, 0, 0);
        readMessages(data);
        getFileInfo(track);
        getDeviceInfo(track);
        getSessionData(track);
        getTrackSegments(track);
        return track;
    }
    
    /**
     * Extract the messages from the FIT data
     * @param fitData Raw FIT file data
     */
    private void readMessages(byte[] fitData)
    {
        FitReader reader=FitReader.getInstance();
        
        InputStream in  = new ByteArrayInputStream(fitData);
        repository      =reader.readInputStream(in, false);
        // You can add here dumpMessageDefintion
        lapMessages     =repository.getAllMessages(MESSAGES_LAP);
        trackMessages   =repository.getAllMessages(MESSAGES_RECORD);
        sessionMessages =repository.getAllMessages(MESSAGES_SESSION);
        eventMessages   =repository.getAllMessages(MESSAGES_EVENT);
    }
    
    /**
     * Process the FIT File information message
     * @param track Track to the add the info to
     */
    private void getFileInfo(Track track)
    {
        int         id;
        String      manufacturer;
        String      product;
        Long        serialNumber;
        String      fileType;
        
        //file_id
        FitMessage message    =repository.getFitMessage(MESSAGETAG_FILEID);
        if (message!=null)
        {
            id          =(int)message.getIntValue(0, MESSAGETAG_MANUFACTURER);
            manufacturer=FitGlobalProfile.getInstance().getTypeValueName(MESSAGETAG_MANUFACTURER, id);
            track.setManufacturer(manufacturer);
            
            id          =(int)message.getIntValue(0, MESSAGETAG_PRODUCT);
            product     =FitGlobalProfile.getInstance().getTypeValueName(MESSAGETAG_GARMINPRODUCT, id);
            track.setProduct(product);
            
            serialNumber=message.getIntValue(0, MESSAGETAG_SERIALNO);
            track.setSerialNumber(serialNumber);
            id          =(int)message.getIntValue(0, MESSAGETAG_TYPE);
            
            fileType    =FitGlobalProfile.getInstance().getTypeValueName(MESSAGETAG_FILE, id);
            track.setFileType(fileType);

            if ("training_center".equals(product))
            {
                isCourse=true;
            }
        }        
    }
    
    /**
     * 
     * @param track 
     */
    private void getDeviceInfo(Track track)
    {
        int id;
        String      manufacturer;
        String      product;
        Long        serialNumber;
        Long        timeOffset;         // s - offset from system time
        String      deviceIndex;
        String      source;
        String      deviceType;
        String      softwareVersion;
        String      deviceExternalHrBle;
        String      deviceExternalHrAnt;
        
        //device_settings
        FitMessage message=repository.getFitMessage(MESSAGETAG_DEVICESETTINGS);
        if (message!=null)
        {
            if (message.getNumberOfRecords()>1)
            {
                LOGGER.info("Found more than one device_settings record");
            }
            timeOffset=message.getIntValue(0, MESSAGETAG_TIMEOFFSET);
            track.setTimeOffset(timeOffset);
        }

        //device_info
        message    =repository.getFitMessage(MESSAGETAG_DEVICEINFO);
        if (message!=null)
        {
            for (int i=0; i<message.getNumberOfRecords();i++)
            {
                id              =(int)message.getIntValue(i, MESSAGETAG_DEVICEINDEX);
                deviceIndex     =FitGlobalProfile.getInstance().getTypeValueName(MESSAGETAG_DEVICEINDEX, id);
                
                id              =(int)message.getIntValue(i, MESSAGETAG_SOURCETYPE);
                source          =FitGlobalProfile.getInstance().getTypeValueName(MESSAGETAG_SOURCETYPE, id);
                
                id              =(int)message.getIntValue(i, MESSAGETAG_DEVICETYPE);

                // source is used on Edge 1040 and Fenix 7, not on GPSMAP 67
                if ("local".equals(source) || source==null)
                {
                    deviceType=FitGlobalProfile.getInstance().getTypeValueName(MESSAGETAG_LOCALDEVTYPE, id);

                    if ("creator".equals(deviceIndex))
                    {
                        id              =(int)message.getIntValue(i, MESSAGETAG_MANUFACTURER);
                        manufacturer    =FitGlobalProfile.getInstance().getTypeValueName(MESSAGETAG_MANUFACTURER, id);
                        track.setManufacturer(manufacturer);
                        
                        id              =(int)message.getIntValue(i, MESSAGETAG_PRODUCT);
                        product         =FitGlobalProfile.getInstance().getTypeValueName(MESSAGETAG_GARMINPRODUCT, id);
                        track.setProduct(product);
                        
                        serialNumber    =message.getIntValue(i, MESSAGETAG_SERIALNO);
                        track.setSerialNumber(serialNumber);
                        
                        double version  =message.getScaledValue(i, MESSAGETAG_SWVERSION);
                        softwareVersion =String.format("%.2f", version);     
                        track.setSoftwareVersion(softwareVersion);
                    }
                    if ("barometer".equals(deviceType))
                    {
                        StringBuilder bld   =new StringBuilder();
                        id                  =(int)message.getIntValue(i, MESSAGETAG_MANUFACTURER);
                        bld.append(FitGlobalProfile.getInstance().getTypeValueName(MESSAGETAG_MANUFACTURER, id));
                        bld.append(" ");  
                        id                  =(int)message.getIntValue(i, MESSAGETAG_PRODUCT);
                        bld.append(FitGlobalProfile.getInstance().getTypeValueName(MESSAGETAG_GARMINPRODUCT, id));
                        double version      =message.getScaledValue(i, MESSAGETAG_SWVERSION);
                        bld.append(String.format(", software version: %.2f", version));    
                        track.setDeviceBarometer(bld.toString());
                    }
                    if ("gps".equals(deviceType) || "glonass".equals(deviceType))
                    {
                        StringBuilder bld   =new StringBuilder();
                        id              =(int)message.getIntValue(i, MESSAGETAG_MANUFACTURER);
                        bld.append(FitGlobalProfile.getInstance().getTypeValueName(MESSAGETAG_MANUFACTURER, id));
                        bld.append(" ");  
                        id              =(int)message.getIntValue(i, MESSAGETAG_PRODUCT);
                        bld.append(FitGlobalProfile.getInstance().getTypeValueName(MESSAGETAG_GARMINPRODUCT, id));
                        double version  =message.getScaledValue(i, MESSAGETAG_SWVERSION);
                        bld.append(String.format(", software version: %.2f", version));  
                        track.setDeviceGps(bld.toString());
                    }
                }
                else if ("bluetooth_low_energy".equals(source))
                {
                    deviceType=FitGlobalProfile.getInstance().getTypeValueName(MESSAGETAG_BLEDEVICETYPE, id);
                    if (MESSAGETAG_HEARTRATE.equals(deviceType))
                    {
                        deviceExternalHrBle=processHrDeviceInfo(message, i, source);
                        track.setDeviceExternalHrBle(deviceExternalHrBle);
                    }
                }
                else if ("antplus".equals(source))
                {
                    deviceType=FitGlobalProfile.getInstance().getTypeValueName(MESSAGETAG_ANTDEVICETYPE, id);
                    if (MESSAGETAG_HEARTRATE.equals(deviceType))
                    {
                        deviceExternalHrAnt=processHrDeviceInfo(message, i, source);
                        track.setDeviceExternalHrAnt(deviceExternalHrAnt);
                    }
                }
            }
        }
    }


    public void getSegmentsFromEvents(Track track)
    {
        int                     size;
        ZonedDateTime           start;
        ZonedDateTime           end;
        TrackSegment            segment;
        boolean                 started;
        int                     event;
        int                     eventType;
        
        started     =false;
        start       =null;
        for (FitMessage message:eventMessages)
        {
            size            =message.getNumberOfRecords();
            for(int i=0; i<size; i++)
            {
                event       =(int)message.getIntValue(i, MESSAGETAG_EVENT);
                eventType   =(int)message.getIntValue(i, MESSAGETAG_EVENTTYPE);
                if (event==TIMEREVENT)
                {
                    if (started)
                    {
                        if (eventType==TIMEREVENT_TIMERSTOPPED)
                        {
                            started     =false;
                            end         =message.getTimeValue(i, MESSAGETAG_TIMESTAMP);
                            segment     =new TrackSegment(start, end);
                            track.getSegmentList().add(segment);
                            LOGGER.info("Segment found on Events: {} - {}", start, end);
                        }
                    }
                    else
                    {
                        if (eventType==TIMEREVENT_TIMERSTARTED)
                        {
                            started     =true;
                            start       =message.getTimeValue(i, MESSAGETAG_TIMESTAMP);
                            // It has been observed with GPSMAP67 with 12 hour activity
                            // that the start timestamp is incorrect
                        }
                    }
                }
            }   
        }
    }      
    
    /**
     * This method parses the FIT lap record and distils the number of laps and
     * adds them to the indicated track as segements.
     * @param track Track to add the segments to
     */
    public void getSegmentsFromLaps(Track track)
    {
        int size;
        ZonedDateTime           segmentStartTime;
        ZonedDateTime           segmentEndTime;
        TrackSegment            segment;
        
        for (FitMessage message:lapMessages)
        {
            size                =message.getNumberOfRecords();
            for (int i=0; i<size; i++)
            {
                segmentStartTime=message.getTimeValue(i, MESSAGETAG_STARTTIME);


                if (segmentStartTime!=null)
                {
                    long elapsedTime    =message.getIntValue(i, MESSAGETAG_ELAPSEDTIME)/MS_PER_S;
                    segmentEndTime      =segmentStartTime.plusSeconds(elapsedTime);
                    segment             =new TrackSegment(segmentStartTime, segmentEndTime);
                    track.getSegmentList().add(segment);
                    LOGGER.info("Segment found on Laps: {} - {}", 
                            segmentStartTime, 
                            segmentEndTime);
                    LOGGER.debug("Lap {} {} - {} {} s", 
                                 message.getIntValue(i, MESSAGETAG_MESSAGEINDEX),
                                 segmentStartTime,
                                 segmentEndTime,
                                 elapsedTime);
                }
                else
                {
                    LOGGER.error("Lap does not contain start and end time");
                }
            }   
        }
    }

    /**
     * This method tries to derive the segments from the list of trackpoints.
     * It assumes a new segment to start when the time difference between
     * the timestamp of a point and its predecesor is larger than a limit
     * @param points List of points to use.
     */
    public void getSegmentsFromTrackPoints(Track track, List<TrackPoint> points)
    {
        track.getSegmentList().clear();
        ZonedDateTime   prevTimestamp   =null;
        boolean         firstPoint      =true;
        TrackSegment    segment         =null;
        for(TrackPoint p:points)
        {
            ZonedDateTime pointTimestamp=p.getDateTime();
            if(firstPoint)
            {
                firstPoint  =false;
                segment     =new TrackSegment();
                segment.setStartTime(pointTimestamp);
                track.getSegmentList().add(segment);
            }
            else
            {
                long seconds=Duration.between(prevTimestamp, pointTimestamp).getSeconds();
                if (seconds>SECONDS_BETWEEN_SEGMENTS)
                {
                    segment.setEndTime(prevTimestamp);
                    LOGGER.info("Segment found on TrackPoints: {} - {}", 
                            segment.getStartTime(), 
                            segment.getEndTime());
                    segment =new TrackSegment();
                    track.getSegmentList().add(segment);
                    segment.setStartTime(pointTimestamp);
                }
            }
            segment.addTrackPoint(p);
            prevTimestamp=pointTimestamp;
        }
        if (segment!=null)
        {
            segment.setEndTime(prevTimestamp);
            LOGGER.info("Segment found on TrackPoints: {} - {}", 
                    segment.getStartTime(), segment.getEndTime());
        }
    }
    
    
    /**
     * Process the track messages
     * @param track Track to add information to
     */
    private void getTrackSegments(Track track)
    {
        if (trackMessages!=null && !trackMessages.isEmpty())
        {
            // Extract the list of trackpoints
            List<TrackPoint> thePoints=getTrackPoints(track);
            // On the Fenix 7 it has been observed that not always 
            // trackpoints are stored in chronological order. Therefore
            // sort the trackpoints to get them in chronological order.
            // For courses we don't want this sorting because timestamps
            // of the course points may not have a meaning
            if (!isCourse)
            {
                thePoints.sort(Comparable::compareTo);
            }
            
            // Get track segments from timer start/stop; only works for tracks
            getSegmentsFromEvents(track);
            track.setSegmentSource("Events");

            // If no segments found, try to get them from the laps
            if (track.getSegmentList().isEmpty())
            {
                if (lapMessages!=null && !lapMessages.isEmpty())
                {
                    // Get data from session
                    getSegmentsFromLaps(track);
                    track.setSegmentSource("Laps");
                }
                else
                {
                    LOGGER.error("Unable to extract segments from track or route");
                }
            }
            
            // When logging long segments (>3h) on the GPSMAP 66sr and GPSMAP 67 the 
            // times of the segments are incorrect. Only the end time of last segment
            // is correct.
            // The timedTime in the session however is 
            // correct. We use this to detect if this is the case: if the 
            // the summed timeTime over the segments deviates to much from the 
            // session timedTime we assume the GPSMAP error
            // If it is, we derive segments from the list of trackpoints.
            //
            // It is a workaround which does not always give the result we want.
            // It may be affected by autostop etc... So we limit to the GPSMAPS
            String product=track.getProduct();
            
            if ("gpsmap67".equals(product) || "gpsmap66sr".equals(product))
            {
                Long timedTimeSegments  =track.getSegments().getTimedTime();
                Long timedTimeSession   =session.getTimedTime();
                if (timedTimeSession!=null && Math.abs(timedTimeSegments-timedTimeSession)>MAX_TIMEDTIME_DEVIATION)
                {
                    LOGGER.warn("Timed time in segments ({} sec) differs from session ({} sec)", timedTimeSegments, session.getTimedTime());
                    // Get the segments from the TrackPoints and add the points to these segments
                    getSegmentsFromTrackPoints(track, thePoints);
                    track.setSegmentSource("TrackPoints");
                }
                else
                {
                    // Add trackpoints to segments
                    track.addTrackpointsToSegments(thePoints);                
                }
            }
            else
            {
                // Add trackpoints to segments
                track.addTrackpointsToSegments(thePoints);                
            }                

            smoothTrack(track);
            
            compressTrack(track, compressionMaxError);
        }
        else 
        {
            compressionMaxError=0.0;
        }
    }
    
    /**
     * Generate the smoothed track
     * @param track Track to generate the smoothed version
     */
    private void smoothTrack(Track track)
    {
        track.getSegments().smoothSegments();
    }    

    /**
     * 
     * @param track
     * @param maxError 
     */
    private void compressTrack(Track track, double maxError)
    {
        compressionMaxError=maxError;
        track.getSegments().compressTrackSegments(maxError);

    } 
    
    /**
     * Processes DeviceInfo message containing external HR info
     * @param message Fit DeviceInfo message
     * @param index Index in message
     * @param source Source value
     * @return String with info
     */
    private String processHrDeviceInfo(FitMessage message, int index, String source)
    {
        FitGlobalProfile p=FitGlobalProfile.getInstance();
        String  info        ="";
        
        int id              =(int)message.getIntValue(index, MESSAGETAG_MANUFACTURER);
        if (id!=65535)
        {
            info            +=p.getTypeValueName(MESSAGETAG_MANUFACTURER, id)+" ";
            if (id==1)
            {
                id          =(int)message.getIntValue(index, MESSAGETAG_PRODUCT);
                if (id!=65535)
                {
                    info    +=p.getTypeValueName(MESSAGETAG_GARMINPRODUCT, id)+" ";
                }
            }
        }
        info                +="serial: "         +message.getIntValue(index, MESSAGETAG_SERIALNO);
        
        info                +=" battery: ";
        id                  =(int)message.getIntValue(index, MESSAGETAG_BATTERYSTATUS);
        if (id!=65535)
        {
            info            += p.getTypeValueName(MESSAGETAG_BATTERYSTATUS, id)+" ";
        }
        double battVoltage  =message.getScaledValue(index, MESSAGETAG_BATTERYVOLTAGE);
        if (battVoltage<255.0)
        {
            info            +=String.format("%4.3f V ", battVoltage);
        }
        int    battLevel    =(int)message.getIntValue(index, MESSAGETAG_BATTERYLEVEL);
        if (battLevel<=100)
        {
            info            +=battLevel+"% ";
        }
        
        long time           =message.getIntValue(index, MESSAGETAG_CUMOPERATINGTIME);
        if (time<4294967295L)
        {
            info            +="operating time: "+Toolbox.toTimeIntervalString(time)+" ";
        }
        
        id                  =(int)message.getIntValue(index, MESSAGETAG_SENSORPOSITION); 
        if (id<255)
        {
            info            +="body position: "+p.getTypeValueName(MESSAGETAG_BODYLOCATION, id)+" ";
        }

        id                  =(int)message.getIntValue(index, MESSAGETAG_ANTNETWORK);
        info                +="type: "+source+"/"+FitGlobalProfile.getInstance().getTypeValueName(MESSAGETAG_ANTNETWORK, id);
        
        LOGGER.info("External HR: {}", info);  
        return info;
    }

    
    /**
     * This method parses the FIT activity record. It destiles the track points
     * @param trackMessages The record holding the 'activity' information
     * @return List of all the valid points found
     */
    private List<TrackPoint> getTrackPoints(Track track)
    {
        Double                  lat;
        Double                  lon;
        ZonedDateTime           dateTime;
        int                     size;
        TrackPoint              point;

        List<TrackPoint> thePoints  =new ArrayList<>();
        int invalidCoordinates      =0;
        int validCoordinates        =0;
        for (FitMessage message:trackMessages)
        {
            size            =message.getNumberOfRecords();
            for (int i=0; i<size; i++)
            {
                dateTime                    =message.getTimeValue(i, MESSAGETAG_TIMESTAMP );
                lat                         =message.getLatLonValue(i, MESSAGETAG_POSITIONLAT);
                lon                         =message.getLatLonValue(i, MESSAGETAG_POSITIONLONG);
                TrackPointBuilder builder   =new TrackPoint.TrackPointBuilder(lat, lon);
                builder.dateTime(dateTime);
                
                // sometimes the first height value of Edge 1040 is nonsence
                Double elevation=null;
                if (message.hasField(MESSAGETAG_ENHALTITUDE))
                {
                    elevation=message.getScaledValue(i, MESSAGETAG_ENHALTITUDE);
                    if (elevation>HEIGHT_MOUNT_EVEREST)
                    {
                        elevation=null;
                    }
                }
                if (elevation==null && message.hasField(MESSAGETAG_CORRALTITUDE))
                {
                    elevation=message.getScaledValue(i, MESSAGETAG_CORRALTITUDE);
                    if (elevation>HEIGHT_MOUNT_EVEREST)
                    {
                        elevation=null;
                    }
                }
                builder.elevation(elevation);
                    
                if (message.hasField(MESSAGETAG_TEMPERATURE))
                {
                    int temp=(int)message.getIntValue(i, MESSAGETAG_TEMPERATURE);
                    // quick and dirty check if value is valid (GPSMAP67)
                    if (temp<127)
                    {
                        builder.temperature(temp);
                    }
                }
                
                if (message.hasField(MESSAGETAG_ENHSPEED))
                {
                    builder.speed(message.getScaledValue(i, MESSAGETAG_ENHSPEED));
                }
                else if (message.hasField(MESSAGETAG_SPEED))
                {
                    builder.speed(message.getScaledValue(i, MESSAGETAG_SPEED));
                }
                    
                if (message.hasField(MESSAGETAG_DISTANCE))
                {
                    double dist=message.getScaledValue(i, MESSAGETAG_DISTANCE);
                    // quick and dirty check if value is valid (GPSMAP67)
                    if (dist>42949672.0)
                    {
                        dist=0.0;
                    }
                    builder.distance(dist);
                }

                if (message.hasField(MESSAGETAG_HEARTRATE))
                {
                    builder.heartrate((int)message.getIntValue(i, MESSAGETAG_HEARTRATE));
                }

                if (message.hasField(MESSAGETAG_ENHRESPRATE))
                {
                    builder.respirationrate(message.getScaledValue(i, MESSAGETAG_ENHRESPRATE));
                }

                if (message.hasField(MESSAGETAG_STAMINA))
                {
                    builder.stamina((int)message.getIntValue(i, MESSAGETAG_STAMINA));
                }

                if (message.hasField(MESSAGETAG_STAMINAPOTENTIAL))
                {
                    builder.staminaPotential((int)message.getIntValue(i, MESSAGETAG_STAMINAPOTENTIAL));
                }

                if (message.hasField(MESSAGETAG_GPSACCURACY))
                {
                    builder.gpsAccuracy((int)message.getIntValue(i, MESSAGETAG_GPSACCURACY)*CM_PER_M); // in cm
                    builder.ehpe((int)message.getIntValue(i, MESSAGETAG_GPSACCURACY)*CM_PER_M);
                }
                else
                {
                    // If no gps accuracy, use the default value set
                    builder.gpsAccuracy((int)(smoothingAccuracy*CM_PER_M)); // in cm
                }
                
                if (message.hasField(MESSAGETAG_NOTFOUND143))
                {
                    builder.unknown((int)message.getIntValue(i, MESSAGETAG_NOTFOUND143));
                }
                
                point       =builder.build();
                if (point.isValid())
                {
                    thePoints.add(point);
                    validCoordinates++;
                }
                else
                {
                    LOGGER.error(String.format("Illegal lat/lon at %s [%7.4f, %7.4f]", 
                                 dateTime.toString(), lat, lon));
                    invalidCoordinates++;
                }
                LOGGER.debug("Trackpoint {} ({}, {})",
                                 dateTime,
                                 lat, lon);
            }
        }
        track.setValidCoordinates(validCoordinates);
        track.setInvalidCoordinates(invalidCoordinates);
        LOGGER.info("Good coordinates {}, wrong coordinates: {}", validCoordinates, invalidCoordinates);
        return thePoints;
    }

    /**
     * Return the int value if the field indicated exists
     * @param message Fit message
     * @param fitRecord  Record index
     * @param field Field tag
     * @return The integer value fo the
     */
    private Integer getIntIfFieldExists(FitMessage message, int fitRecord, String field, int min, int max)
    {
        Integer value=null;
        if (message.hasField(field))
        {
            value   =(int)message.getIntValue(fitRecord, field);
            if (value<min || value>max)
            {
                value=null;
            }
        }
        return value;
    }
    
    /**
     * Return the int value if the field indicated exists
     * @param message Fit message
     * @param fitRecord  Record index
     * @param field Field tag
     * @return The integer value fo the
     */
    private Double getScaledIfFieldExists(FitMessage message, int fitRecord, String field, double min, double max)
    {
        Double value=null;
        if (message.hasField(field))
        {
            value   =message.getScaledValue(fitRecord, field);
            if (value<min || value>max)
            {
                value=null;
            }
        }
        return value;
    }
    

    /**
     * Derive information from FIT session messages and add it to the track 
     * @param track 
     */
    private void getSessionData(Track track)
    {
        int                     size;
        int                     id;
        session =new TrackSession();
        for (FitMessage message:sessionMessages)
        {
            size                    =message.getNumberOfRecords();
            for(int i=0; i<size; i++)
            {
                ZonedDateTime start =message.getTimeValue(i, MESSAGETAG_STARTTIME);
                long elapsed        =message.getIntValue(i, MESSAGETAG_ELAPSEDTIME)/MS_PER_S;
                session.setStartTime(start);
                session.setEndTime(message.getTimeValue(i, MESSAGETAG_TIMESTAMP ));       // This is not always supported correctly
//                session.setEndTime(start.plusSeconds(elapsed));               // Better alternative?
                session.setElapsedTime(elapsed);
                session.setTimedTime(message.getIntValue(i, MESSAGETAG_TOTTIMERTIME)/MS_PER_S);
                session.setStartLat(message.getLatLonValue(i, MESSAGETAG_STARTPOSITIONLAT));
                session.setStartLon(message.getLatLonValue(i, MESSAGETAG_STARTPOSITIONLONG));
                session.setDistance(message.getScaledValue(i, MESSAGETAG_TOTALDISTANCE));
                
                // We've seen an anomaly on the GPSMAP 67 on a 12 hours recording
                // The starttime was incorrect and 4 hours before the endtime i.s.o 12 hours
                
                if (message.hasField(MESSAGETAG_ENHAVGSPEED))
                {
                    session.setAverageSpeed(message.getScaledValue(i, MESSAGETAG_ENHAVGSPEED)*KMH_PER_MS);
                }
                else if (message.hasField(MESSAGETAG_AVGSPEED))
                {
                    session.setAverageSpeed(message.getScaledValue(i, MESSAGETAG_AVGSPEED)*KMH_PER_MS);
                }
                if (message.hasField(MESSAGETAG_ENHMAXSPEED))
                {
                    session.setMaxSpeed(message.getScaledValue(i, MESSAGETAG_ENHMAXSPEED)*KMH_PER_MS);
                }
                else if (message.hasField(MESSAGETAG_MAXSPEED))
                {
                    session.setMaxSpeed(message.getScaledValue(i, MESSAGETAG_MAXSPEED)*KMH_PER_MS);
                }
                
                session.setGrit(message.getFloatValue(i, MESSAGETAG_TOTALGRIT));
                session.setFlow(message.getFloatValue(i, MESSAGETAG_AVGFLOW));
                session.setJumpCount(getIntIfFieldExists(message, i, MESSAGETAG_JUMPCOUNT, 0, 0xfffe));
                session.setCalories(message.getScaledValue(i, MESSAGETAG_TOTALCALORIES));

                session.setAscent(getIntIfFieldExists(message, i, MESSAGETAG_TOTALASCENT, 0, 0xfffe));
                session.setDescent(getIntIfFieldExists(message, i, MESSAGETAG_TOTALDESCENT, 0, 0xfffe));
                session.setMode(message.getStringValue(i, MESSAGETAG_MODE));
                
                session.setMinTemperature(getIntIfFieldExists(message, i, MESSAGETAG_MINTEMPERATURE, -126, 126));
                session.setAvgTemperature(getIntIfFieldExists(message, i, MESSAGETAG_AVGTEMPERATURE, -126, 126));
                session.setMaxTemperature(getIntIfFieldExists(message, i, MESSAGETAG_MAXTEMPERATURE, -126, 126));
                
                session.setAvgHeartRate(getIntIfFieldExists(message, i, MESSAGETAG_AVGHEARTRATE, 0, 254));
                session.setMaxHeartRate(getIntIfFieldExists(message, i, MESSAGETAG_MAXHEARTRATE, 0, 254));
                
                session.setMinRespirationRate(getScaledIfFieldExists(message, i, MESSAGETAG_ENHMINRESPRATE, 0.0, 655.0));
                session.setAvgRespirationRate(getScaledIfFieldExists(message, i, MESSAGETAG_ENHAVGRESPRATE, 0.0, 655.0));
                session.setMaxRespirationRate(getScaledIfFieldExists(message, i, MESSAGETAG_ENHMAXRESPRATE, 0.0, 655.0));
                session.setAvgCadence(getIntIfFieldExists(message, i, MESSAGETAG_AVGCADENCE, 0, 254));
                session.setMaxCadence(getIntIfFieldExists(message, i, MESSAGETAG_MAXCADENCE, 0, 254));
                session.setAvgPower(getIntIfFieldExists(message, i, MESSAGETAG_AVGPOWER, 0,0xfffe));
                session.setMaxPower(getIntIfFieldExists(message, i, MESSAGETAG_MAXPOWER, 0, 0xfffe));
                session.setAvgStrokeDistance(getScaledIfFieldExists(message, i, MESSAGETAG_AVGSTROKEDISTANCE, 0.0, 655.0));
                session.setTotalCycles(getIntIfFieldExists(message, i, MESSAGETAG_TOTALCYCLES, 0, 0x7ffffffe));
                session.setTotalAerobicTrainingEffect(getScaledIfFieldExists(message, i, MESSAGETAG_TOTALAERTRAINING, 0.0, 655.0));
                session.setTotalAnaerobicTrainingEffect(getScaledIfFieldExists(message, i, MESSAGETAG_TOTALANAERTRAINING, 0.0, 655.0));
                session.setExerciseLoad(getScaledIfFieldExists(message, i, MESSAGETAG_TRAININGLOAD, 0.0, 655.0));
                
                id=(int)message.getIntValue(0, MESSAGETAG_SPORT);
                session.setSport(FitGlobalProfile.getInstance().getTypeValueName(MESSAGETAG_SPORT, id));
                id=(int)message.getIntValue(0, MESSAGETAG_SUBSPORT);
                session.setSubSport(FitGlobalProfile.getInstance().getTypeValueName(MESSAGETAG_SUBSPORT, id));
                
                session.sessionInfo((int)message.getIntValue(i, MESSAGETAG_MESSAGEINDEX));
                track.setSession(session);
            }   
        }
    }


}
