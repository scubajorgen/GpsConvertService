/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/JUnit5TestClass.java to edit this template
 */
package net.studioblueplanet.gpsconvertservice.converter;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.List;
import net.studioblueplanet.gpsconvertservice.data.Track;
import net.studioblueplanet.gpsconvertservice.data.TrackPoint;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 *
 * @author jorgen
 */
class ConverterFitTest
{
    /**
     * Test of convert method, of class ConverterFit.
     * FIT file from Garmin Edge 830 bike computer
     */
    @Test
    void testConvert01() throws IOException
    {
        System.out.println("convert - Garmin Edge 830 - Two Segments");
        File file=new File("src/test/resources/2022-03-20-11-57-12.fit");
        byte[] data = Files.readAllBytes(file.toPath());
        ConverterTrackFit instance = new ConverterTrackFit();
        
        Track result = instance.convert("testDevice", "test.fit", data);
        
        assertNotNull(result);

        assertEquals("test.fit"                 , result.getFileName());
        assertEquals("testDevice"               , result.getDeviceName());

        
        // Session data
        assertEquals("OFF ROAD"                 , result.getMode());
        assertEquals("cycling"                  , result.getSport());
        assertEquals("cyclocross"               , result.getSubSport());
        assertEquals("20220320"                 , result.getStartDate());
        assertEquals("2022-03-20T10:57:12Z[UTC]", result.getStartTime().toString());
        assertEquals("2022-03-20T10:58:38Z[UTC]", result.getEndTime().toString());
        assertEquals(45L                        , result.getTimedTime());
        assertEquals(61L                        , result.getElapsedTime());

        assertEquals(53.01272911950946          , result.getStartLat());
        assertEquals(6.724840560927987          , result.getStartLon());
        assertEquals(14.45                      , result.getDistance());
        assertEquals(1.1412                     , result.getAverageSpeed());
        assertEquals(4.8708                     , result.getMaxSpeed());
        assertEquals(3                          , result.getAscent());
        assertEquals(0                          , result.getDescent());
        assertEquals(1.0                        , result.getCalories());
        assertEquals(0.16875000298023224        , result.getGrit());
        assertEquals(7.103477478027344          , result.getFlow());
        assertEquals(0                          , result.getJumpCount());
        assertNull(result.getAvgHeartRate());
        assertNull(result.getMaxHeartRate());
        assertNull(result.getAvgRespirationRate());
        assertNull(result.getMinRespirationRate());
        assertNull(result.getMaxRespirationRate());
        assertNull(result.getAvgCadence());
        assertNull(result.getMaxCadence());
        assertNull(result.getAvgPower());
        assertNull(result.getMaxPower());
        assertEquals(21                         , result.getAvgTemperature());
        assertEquals(20                         , result.getMinTemperature());
        assertEquals(21                         , result.getMaxTemperature());
        assertNull(result.getAvgStrokeDistance());
        assertNull(result.getTotalCycles());
        assertEquals(0.0                        , result.getTotalAerobicTrainingEffect());
        assertEquals(0.0                        , result.getTotalAnaerobicTrainingEffect());
        assertEquals(0.213470458984375          , result.getExerciseLoad());
        
        // Device & Software
        assertEquals("edge_830"                 , result.getProduct());
        assertEquals("garmin"                   , result.getManufacturer());
        assertEquals(3366957239L                , result.getSerialNumber());
        assertEquals("9.10"                     , result.getSoftwareVersion());
        assertEquals("activity"                 , result.getFileType());
        assertEquals("Track (cycling - cyclocross) with 2 segments (10, 18 points) and 0 waypoints", result.getTrackInfo());
        
        // Track
        assertEquals(2                          , result.getSegmentList().size());
        assertEquals("Events"                   , result.getSegmentSource());
        
        List<TrackPoint> points=result.getTrackPoints(0);
        assertEquals(10                         , points.size());
        TrackPoint p=points.get(0);
        assertEquals(53.01272911950946          , p.getLatitude());
        assertEquals(6.724840560927987          , p.getLongitude());
        assertEquals(13.8                       , p.getElevation(), 0.1);
        assertEquals("2022-03-20T10:57:12Z[UTC]", p.getDateTime().toString());
        assertEquals(0.0                        , p.getSpeed());
        assertEquals(0.0                        , p.getDistance());
        assertEquals(20                         , p.getTemperature());
        assertEquals(255                        , p.getHeartrate());
        
        assertEquals(28                         , result.getValidCoordinates());
        assertEquals(0                          , result.getInvalidCoordinates());
    }

    /**
     * Test of convert method, of class ConverterFit.
     * FIT file from Garmin Fenix 7 with external HR
     */
    @Test
    void testConvert02() throws IOException
    {
        System.out.println("convert - Fenix 7, with external HR");
        File file=new File("src/test/resources/2023-11-22-19-57-27-external.fit");
        byte[] data = Files.readAllBytes(file.toPath());
        ConverterTrackFit instance = new ConverterTrackFit();
        
        Track result = instance.convert("testDevice", "test.fit", data);
        assertNotNull(result);

        // Device & Software
        assertEquals("fenix7"                       , result.getProduct());
        assertEquals("garmin"                       , result.getManufacturer());
        assertEquals(3408468714L                    , result.getSerialNumber());
        assertEquals("14.68"                        , result.getSoftwareVersion());
        assertEquals("activity"                     , result.getFileType());
        assertEquals("Track (cycling - mountain) "+
                     "with 1 segments (123 points) "+
                     "and 0 waypoints"              , result.getTrackInfo());

        
        assertEquals("20231122"                     , result.getStartDate());
        assertEquals("2023-11-22T18:57:27Z[UTC]"    , result.getStartTime().toString());
        assertEquals("2023-11-22T18:59:40Z[UTC]"    , result.getEndTime().toString());
        assertEquals(121L                           , result.getTimedTime());
        assertEquals(121L                           , result.getElapsedTime());
        
        assertNull(result.getDeviceExternalHrAnt());
        assertEquals("serial: 2017225 battery: new"+
                     " 100% type: "+
                     "bluetooth_low_energy/antplus" , result.getDeviceExternalHrBle());

        // Track
        assertEquals(1                              , result.getSegmentList().size());
        List<TrackPoint> points=result.getTrackPoints(0);
        assertEquals(123                            , points.size());
        assertEquals(65                             , points.get(0).getHeartrate());
        
        assertEquals(123                            , result.getValidCoordinates());
        assertEquals(0                              , result.getInvalidCoordinates());
    }

    /**
     * Test of convert method, of class ConverterFit.
     * FIT file from Garmin Edge 1040 with external HR
     */
    @Test
    void testConvert03() throws IOException
    {
        System.out.println("convert - Edge 1040, with external HR");
        File file               =new File("src/test/resources/2025-02-20-15-48-40-external.fit");
        byte[] data             = Files.readAllBytes(file.toPath());
        ConverterTrackFit instance   = new ConverterTrackFit();
        
        Track result = instance.convert("testDevice", "test.fit", data);
        assertNotNull(result);

        // Device & Software
        assertEquals("edge_1040"                            , result.getProduct());
        assertEquals("garmin"                               , result.getManufacturer());
        assertEquals(3483853872L                            , result.getSerialNumber());
        assertEquals("25.25"                                , result.getSoftwareVersion());
        assertEquals("activity"                             , result.getFileType());
        assertEquals("Track (cycling - gravel_cycling)"+
                     " with 1 segments (6657 points) and "+
                     "0 waypoints"                          , result.getTrackInfo());

        assertNull(result.getDeviceExternalHrBle());
        assertEquals("garmin hrm_dual serial: 3498347966 "+
                     "battery: ok 2.984 V operating time: "+
                      "13h35'32\" type: antplus/antplus"    , result.getDeviceExternalHrAnt());

        // Track
        assertEquals(1                              , result.getSegmentList().size());
        List<TrackPoint> points=result.getTrackPoints(0);
        assertEquals(6657                           , points.size());
        assertEquals(102                            , points.get(0).getHeartrate());
        
        assertEquals(6657                           , result.getValidCoordinates());
        assertEquals(0                              , result.getInvalidCoordinates());
    }
    
    /**
     * Test of convert method, of class ConverterFit.
     * FIT file from Garmin Edge 1040 with external HR
     */
    @Test
    void testConvert04() throws IOException
    {
        System.out.println("convert - Fenix 7, Swimming");
        File file               =new File("src/test/resources/2024-09-25-09-32-00-greece.fit");
        byte[] data             = Files.readAllBytes(file.toPath());
        ConverterTrackFit instance   = new ConverterTrackFit();
        
        Track result = instance.convert("testDevice", "test.fit", data);
        assertNotNull(result);

        // Device & Software
        assertEquals("fenix7"                               , result.getProduct());
        assertEquals("garmin"                               , result.getManufacturer());
        assertEquals(3408468714L                            , result.getSerialNumber());
        assertEquals("18.14"                                , result.getSoftwareVersion());
        assertEquals("activity"                             , result.getFileType());
        assertEquals("Track (swimming - open_water) "+
                     "with 1 segments (4516 points) "+
                     "and 0 waypoints"                      , result.getTrackInfo());

        assertEquals("20240925"                             , result.getStartDate());
        assertEquals("2024-09-25T06:32Z[UTC]"               , result.getStartTime().toString());
        assertEquals("2024-09-25T06:32Z[UTC]"               , result.getEndTime().toString());
        assertEquals(4514L                                  , result.getTimedTime());
        assertEquals(4514L                                  , result.getElapsedTime());
        
        assertNull(result.getDeviceExternalHrBle());
        assertNull(result.getDeviceExternalHrAnt());

        // Track
        assertEquals("swimming - open_water"                , result.getSportDescription());
        assertEquals(1                                      , result.getSegmentList().size());
        List<TrackPoint> points=result.getTrackPoints(0);
        assertEquals(4516                                   , points.size());
        assertEquals(83                                     , points.get(0).getHeartrate());
        
        assertEquals(4516                                   , result.getValidCoordinates());
        assertEquals(0                                      , result.getInvalidCoordinates());
    }

    /**
     * Test of convert method, of class ConverterFit.
     * FIT file from Garmin Edge 1040 with external HR
     */
    @Test
    void testConvert05() throws IOException
    {
        System.out.println("convert - Garmin Edge 830 - One segment");
        File file               =new File("src/test/resources/2021-05-08-10-18-29.fit");
        byte[] data             = Files.readAllBytes(file.toPath());
        ConverterTrackFit instance   = new ConverterTrackFit();
        
        Track result            = instance.convert("testDevice", "test.fit", data);
        assertNotNull(result);

        // Device & Software
        assertEquals("edge_830"                             , result.getProduct());
        assertEquals("garmin"                               , result.getManufacturer());
        assertEquals(3366957239L                            , result.getSerialNumber());
        assertEquals("7.10"                                 , result.getSoftwareVersion());
        assertEquals("activity"                             , result.getFileType());
        assertEquals("Track (cycling - gravel_cycling) "+
                     "with 1 segments (5023 points) and "+
                     "0 waypoints"                          , result.getTrackInfo());

        assertNull(result.getDeviceExternalHrBle());
        assertNull(result.getDeviceExternalHrAnt());

        // Track
        assertEquals(1                                      , result.getSegmentList().size());
        List<TrackPoint> points=result.getTrackPoints(0);
        assertEquals(5023                                   , points.size());
        assertEquals(255                                    , points.get(0).getHeartrate());
        
        assertEquals(5023                                   , result.getValidCoordinates());
        assertEquals(0                                      , result.getInvalidCoordinates());
        
        assertEquals("Events"                               , result.getSegmentSource());
        assertEquals(8457                                   , result.getTimedTime());
        assertEquals(8457                                   , result.getElapsedTime());
    }

    /**
     * Test of convert method, of class ConverterFit.
     * FIT file from Fenix 7 with invalid coordinates
     */
    @Test
    void testConvert06() throws IOException
    {
        System.out.println("convert - Fenix 7 - Invalid coordinates");
        File file               =new File("src/test/resources/2023-06-06-17-18-00.fit");
        byte[] data             = Files.readAllBytes(file.toPath());
        ConverterTrackFit instance   = new ConverterTrackFit();
        
        Track result            = instance.convert("testDevice", "test.fit", data);
        assertNotNull(result);

        // Device & Software
        assertEquals("fenix7"                               , result.getProduct());
        assertEquals("garmin"                               , result.getManufacturer());
        assertEquals(3408468714L                            , result.getSerialNumber());
        assertEquals("13.22"                                , result.getSoftwareVersion());
        assertEquals("activity"                             , result.getFileType());
        assertEquals("Track (generic - generic) with 1 "+
                     "segments (1405 points) "+
                     "and 0 waypoints"                      , result.getTrackInfo());

        // Track
        assertEquals(1                                      , result.getSegmentList().size());
        List<TrackPoint> points=result.getTrackPoints(0);
        assertEquals(1405                                   , points.size());
        
        assertEquals(1405                                   , result.getValidCoordinates());
        assertEquals(748                                    , result.getInvalidCoordinates());
    }

    /**
     * Test of convert method, of class ConverterFit.
     * FIT file from Edge 1040 with invalid first height value and
     * non-chronologically stored trackpoints
     */
    @Test
    void testConvert07() throws IOException
    {
        System.out.println("convert - Edge 1040 - Invalid first height");
        File file               =new File("src/test/resources/2025-05-14-16-39-24_cycle_edge1040.fit");
        byte[] data             = Files.readAllBytes(file.toPath());
        ConverterTrackFit instance   = new ConverterTrackFit();
        
        Track result            = instance.convert("testDevice", "test.fit", data);
        assertNotNull(result);

        // Device & Software
        assertEquals("edge_1040"                            , result.getProduct());
        assertEquals("garmin"                               , result.getManufacturer());
        assertEquals(3483853872L                            , result.getSerialNumber());
        assertEquals("27.13"                                , result.getSoftwareVersion());
        assertEquals("activity"                             , result.getFileType());
        assertEquals("Track (cycling - gravel_cycling) "+
                     "with 1 segments (9090 points) and "+
                     "0 waypoints"                          , result.getTrackInfo());

        // Track
        assertEquals(1                                      , result.getSegmentList().size());
        List<TrackPoint> points=result.getTrackPoints(0);
        assertEquals(9090                                   , points.size());
        assertNull(points.get(0).getElevation());
        assertEquals(15.8, points.get(1).getElevation(), 0.001);
        
        // Make sure points are sorted chronologically
        TrackPoint prev=points.get(0);
        for (int i=1;i<points.size();i++)
        {
            TrackPoint pnt=points.get(i);
            assertTrue(pnt.compareTo(prev)>0);
            prev=pnt;
        }
    }

    
    /**
     * Test of getNumberOfSegments method, of class Track.
     */
    @Test
    void testSegmentation() throws IOException
    {

        ConverterTrackFit instance   = new ConverterTrackFit();
        File    file;
        Track   result;
        byte[] data;
        
        System.out.println("Segmentation - events");
        file                    =new File("src/test/resources/test_gpsmap67_short_onesegment.fit");
        data                    = Files.readAllBytes(file.toPath());
        result                  = instance.convert("GPSMAP 67", "test.fit", data);
        assertEquals("gpsmap67"                             , result.getProduct());
        assertEquals(1                                      , result.getSegmentList().size());
        assertEquals("2025-02-24T17:01:16Z[UTC]"            , result.getSegmentList().get(0).getStartTime().toString());
        assertEquals("2025-02-24T17:32:29Z[UTC]"            , result.getSegmentList().get(0).getEndTime().toString());
        assertEquals("Events"                               , result.getSegmentSource());

        System.out.println("Segmentation - laps");
        file                    =new File("src/test/resources/Gerolsteiner_Felsenpfad.fit");
        data                    = Files.readAllBytes(file.toPath());
        result                  = instance.convert("Connect", "test.fit", data);
        assertEquals("connect"                              , result.getProduct());
        assertEquals("2022-11-08T19:00:39Z[UTC]"            , result.getSegments().get(0).getStartTime().toString());
        assertEquals("2022-11-08T21:52:54Z[UTC]"            , result.getSegments().get(0).getEndTime().toString());
        assertEquals("Laps"                                 , result.getSegmentSource());


        // The GPSMAP 66sr and 67 anomalies when segments are long (>~3h)
        System.out.println("Segmentation - TrackPoints, one segment");
        file                    =new File("src/test/resources/test_gpsmap67_long_onesegment.fit");
        data                    = Files.readAllBytes(file.toPath());
        result                  = instance.convert("GPSMAP 67", "test.fit", data);
        assertEquals(1                                      , result.getSegmentList().size());
        assertEquals("2025-03-09T08:13:44Z[UTC]"            , result.getSegments().get(0).getStartTime().toString());
        assertEquals("2025-03-09T14:30:11Z[UTC]"            , result.getSegments().get(0).getEndTime().toString());
        assertEquals("TrackPoints"                          , result.getSegmentSource());

        // The GPSMAP 66sr and 67 anomalies when segments are long (>~3h)
        System.out.println("Segmentation - TrackPoints, multi segment");
        file                    =new File("src/test/resources/test_gpsmap67_long_multisegment.fit");
        data                    = Files.readAllBytes(file.toPath());
        result                  = instance.convert("GPSMAP 67", "test.fit", data);
        assertEquals(3                                      , result.getSegmentList().size());
        assertEquals("2025-03-10T06:43:10Z[UTC]"            , result.getSegments().get(0).getStartTime().toString());
        assertEquals("2025-03-10T09:45:29Z[UTC]"            , result.getSegments().get(0).getEndTime().toString());
        assertEquals("2025-03-10T12:45:28Z[UTC]"            , result.getSegments().get(1).getStartTime().toString());
        assertEquals("2025-03-10T12:49:58Z[UTC]"            , result.getSegments().get(1).getEndTime().toString());
        assertEquals("2025-03-10T12:50:59Z[UTC]"            , result.getSegments().get(2).getStartTime().toString());
        assertEquals("2025-03-10T16:21:28Z[UTC]"            , result.getSegments().get(2).getEndTime().toString());
        assertEquals("TrackPoints"                          , result.getSegmentSource());
    }
}
