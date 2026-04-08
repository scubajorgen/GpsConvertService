/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/JUnit5TestClass.java to edit this template
 */
package net.studioblueplanet.gpsconvertservice.data;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import net.studioblueplanet.gpsconvertservice.converter.TestTrack;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 *
 * @author jorgen
 */
class TrackTest
{
    private Track testTrack;
    private List<Location> waypoints;
    private Location location1;
    private Location location2;
    private Location location3;
    private Location location4;
    private Location location5;
    
    @BeforeEach
    void setUp()
    {
        ZoneId          zoneId  = ZoneId.of("UTC+1");
        ZonedDateTime   zdt     = ZonedDateTime.of(2015, 11, 30, 23, 45, 59, 0, zoneId);        

        testTrack=TestTrack.testTrack();
        waypoints = new ArrayList<>();
        location1=new Location("test1", "", null, zdt.minusSeconds(1) , 0.0, 0.0, 0.0, "0001"); // out
        location2=new Location("test2", "", null, zdt                 , 0.0, 0.0, 0.0, "0002"); // in
        location3=new Location("test3", "", null, zdt.plusSeconds(60) , 0.0, 0.0, 0.0, "0003"); // in
        location4=new Location("test4", "", null, zdt.plusSeconds(117), 0.0, 0.0, 0.0, "0004"); // in
        location5=new Location("test5", "", null, zdt.plusSeconds(118), 0.0, 0.0, 0.0, "0005"); // out
        waypoints.add(location1);
        waypoints.add(location2);
        waypoints.add(location3);
        waypoints.add(location4);
        waypoints.add(location5);
    }

    /**
     * Test of clear method, of class Track.
     */
    @Test
    void testClear()
    {
        System.out.println("clear");
        Track instance = testTrack;
        assertEquals(1, instance.getWaypoints().size());
        assertEquals(1, instance.getSegmentList().size());
        instance.clear();
        assertEquals(0, instance.getWaypoints().size());
        assertEquals(0, instance.getSegmentList().size());
    }

    /**
     * Test of setTrackWaypoints method, of class Track.
     * Clears existing waypoints and replaces them by 
     */
    @Test
    void testSetTrackWaypoints()
    {
        System.out.println("setTrackWaypoints");
        // Track ranges from 2025-11-30 23:45:59; End: 2025-11-30 23:47:56

        
        Track instance = testTrack;
        assertEquals(1, instance.getWaypoints().size());
        instance.setTrackWaypoints(waypoints);
        assertEquals(3, instance.getWaypoints().size());
        assertEquals(location2, instance.getWaypoints().get(0));
        assertEquals(location3, instance.getWaypoints().get(1));
        assertEquals(location4, instance.getWaypoints().get(2));
    }

    /**
     * Test of addWaypoint method, of class Track.
     */
    @Test
    void testAddWaypoint()
    {
        System.out.println("addWaypoint");
        Location location1=new Location("test1", "", null, ZonedDateTime.parse("2015-11-30T23:45:58Z"), 0.0, 0.0, 0.0, "0006"); // out
        Track instance = testTrack;
        assertEquals(1, instance.getWaypoints().size());
        instance.addWaypoint(location1);
        assertEquals(2, instance.getWaypoints().size());
    }

    /**
     * Test of addTrackWaypoints method, of class Track.
     * Adds waypoints to existing waypoints if their datetime is in range of the Track
     */
    @Test
    void testAddTrackWaypoints()
    {
        System.out.println("addTrackWaypoints");
        // Track ranges from 2025-11-30 23:45:59; End: 2025-11-30 23:47:56
        Track instance = testTrack;
        assertEquals(1, instance.getWaypoints().size());
        instance.addTrackWaypoints(waypoints);
        assertEquals(4, instance.getWaypoints().size());
        assertEquals(location2, instance.getWaypoints().get(1));
        assertEquals(location3, instance.getWaypoints().get(2));
        assertEquals(location4, instance.getWaypoints().get(3));
    }

    /**
     * Test of addTrackpointsToSegments method, of class Track.
     * Add points to segment based on time stamp: only add if within range
     */
    @Test
    void testAddTrackpointsToSegments()
    {
        System.out.println("addTrackpointsToSegments");
        List<TrackPoint> points = new ArrayList<>();
        ZoneId zoneId = ZoneId.of("UTC+1");
        int accuracy=5000;
        int ehpe    =500;
        ZonedDateTime zdt = ZonedDateTime.of(2015, 11, 30, 23, 45, 59, 0, zoneId);
        TrackPoint point=new TrackPoint.TrackPointBuilder(53.013575,   6.718100)
                            .dateTime(zdt.plusSeconds(110))
                            .elevation(0.0)
                            .speed(0.0)
                            .distance(0.0)
                            .temperature(0)
                            .heartrate(0)
                            .ehpe(ehpe)
                            .gpsAccuracy(accuracy)
                            .build();
        points.add(point);
        point=new TrackPoint.TrackPointBuilder(53.013575,   6.718100)
                            .dateTime(zdt.plusSeconds(118))
                            .elevation(0.0)
                            .speed(0.0)
                            .distance(0.0)
                            .temperature(0)
                            .heartrate(0)
                            .ehpe(ehpe)
                            .gpsAccuracy(accuracy)
                            .build();
        points.add(point);

        Track instance = testTrack;
        // Test track has 14 points
        assertEquals(14, instance.getSegmentList().get(0).getNumberOfTrackPoints());
        instance.addTrackpointsToSegments(points);
        assertEquals(15, instance.getSegmentList().get(0).getNumberOfTrackPoints());
    }

    /**
     * Test of getTrackPoints method, of class Track.
     */
    @Test
    void testGetTrackPoints()
    {
        System.out.println("getTrackPoints");
        int segment = 0;
        Track instance = testTrack;
        List<TrackPoint> result = instance.getTrackPoints(segment);
        assertEquals(14, result.size());
        assertEquals("2015-11-30T23:45:59+01:00[UTC+01:00]", result.get(0).getDateTime().toString());
    }

    /**
     * Test of getSegmentList method, of class Track.
     */
    @Test
    void testGetSegmentList()
    {
        System.out.println("getSegmentList");
        Track instance = testTrack;
        List<TrackSegment> result = instance.getSegmentList();
        assertEquals(1, result.size());
        assertEquals("2015-11-30T23:45:59+01:00[UTC+01:00]", result.get(0).getStartTime().toString());
        assertEquals("2015-11-30T23:47:56+01:00[UTC+01:00]", result.get(0).getEndTime().toString());
    }

    /**
     * Test of appendTrackSegment method, of class Track.
     */
    @Test
    void testAppendTrackSegment()
    {
        System.out.println("appendTrackSegment");
        Track instance = testTrack;
        assertEquals(1, instance.getSegmentList().size());
        TrackSegment result = instance.appendTrackSegment();
        assertNotNull(result);
        assertEquals(2, instance.getSegmentList().size());
        assertEquals(instance.getSegmentList().get(1), result);
    }

    /**
     * Test of getTrackInfo method, of class Track.
     */
    @Test
    void testGetTrackInfo()
    {
        System.out.println("getTrackInfo");
        Track instance = testTrack;
        String result = instance.getTrackInfo();
        assertEquals("Track (sport - subSport) with 1 segments (14 points) and 1 waypoints", result);
    }

    /**
     * Test of getTrackInfo2 method, of class Track.
     */
    @Test
    void testGetTrackInfo2()
    {
        System.out.println("getTrackInfo2");
        Track instance = testTrack;
        String result = instance.getTrackInfo2();
        assertEquals("Activity: sport - subSport\n" +
                     "Segments: 1 (based on null), points: 14, compressed: 3 (21%), waypoints: 1\n" +
                     "Valid points: 0, invalid points: 0 (0%, omitted)\n" +
                     "Device: tstDevice, sw: null", result);
    }

    /**
     * Test of setBehaviour method, of class Track.
     */
    @Test
    void testSetBehaviour()
    {
        System.out.println("setBehaviour");
        Track instance = testTrack;
        // Raw
        boolean smoothed = false;
        boolean compressed = false;
        instance.setBehaviour(smoothed, compressed);
        assertEquals(14, instance.getTrackPoints(0).size());
        // Compressed
        smoothed=false;
        compressed=true;
        instance.setBehaviour(smoothed, compressed);
        assertEquals(3, instance.getTrackPoints(0).size());
        // Smoothed
        smoothed=true;
        compressed=false;
        instance.setBehaviour(smoothed, compressed);
        assertEquals(14, instance.getTrackPoints(0).size());
        // Smoothed and compressed
        smoothed=true;
        compressed=true;
        instance.setBehaviour(smoothed, compressed);
        assertEquals(7, instance.getTrackPoints(0).size());
    }

    /**
     * Test of getElapsedTime method, of class Track.
     */
    @Test
    void testGetElapsedTime()
    {
        System.out.println("getElapsedTime");
        Track instance = testTrack;
        Long result = instance.getElapsedTime();
        assertEquals(120L, result);
    }

    /**
     * Test of getTimedTime method, of class Track.
     */
    @Test
    void testGetTimedTime()
    {
        System.out.println("getTimedTime");
        assertEquals(118L, testTrack.getTimedTime());
    }

    /**
     * Test of getStartLat method, of class Track.
     */
    @Test
    void testGetStartLat()
    {
        System.out.println("getStartLat");
        assertEquals(52.0, testTrack.getStartLat(), 0.0000001);
    }

    /**
     * Test of getStartLon method, of class Track.
     */
    @Test
    void testGetStartLon()
    {
        System.out.println("getStartLon");
        assertEquals(6.0, testTrack.getStartLon(), 0.0000001);
    }

    /**
     * Test of getDistance method, of class Track.
     */
    @Test
    void testGetDistance()
    {
        System.out.println("getDistance");
        assertEquals(500.0, testTrack.getDistance(), 0.001);
    }

    /**
     * Test of getAverageSpeed method, of class Track.
     */
    @Test
    void testGetAverageSpeed()
    {
        System.out.println("getAverageSpeed");
        assertEquals(10.0, testTrack.getAverageSpeed(), 0.001);
    }

    /**
     * Test of getMaxSpeed method, of class Track.
     */
    @Test
    void testGetMaxSpeed()
    {
        System.out.println("getMaxSpeed");
        assertEquals(11.0, testTrack.getMaxSpeed(), 0.001);
    }

    /**
     * Test of getAscent method, of class Track.
     */
    @Test
    void testGetAscent()
    {
        System.out.println("getAscent");
        assertEquals(100, testTrack.getAscent());

    }

    /**
     * Test of getDescent method, of class Track.
     */
    @Test
    void testGetDescent()
    {
        System.out.println("getDescent");
        assertEquals(101, testTrack.getDescent());
    }

    /**
     * Test of getSport method, of class Track.
     */
    @Test
    void testGetSport()
    {
        System.out.println("getSport");
        assertEquals("sport", testTrack.getSport());
    }

    /**
     * Test of getSubSport method, of class Track.
     */
    @Test
    void testGetSubSport()
    {
        System.out.println("getSubSport");
        assertEquals("subSport", testTrack.getSubSport());
    }

    /**
     * Test of getSportDescription method, of class Track.
     */
    @Test
    void testGetSportDescription()
    {
        System.out.println("getSportDescription");
        assertEquals("sport - subSport", testTrack.getSportDescription());
        testTrack.getSession().setSport(null);
        assertNull(testTrack.getSportDescription());
    }

    /**
     * Test of getMinTemperature method, of class Track.
     */
    @Test
    void testGetMinTemperature()
    {
        System.out.println("getMinTemperature");
        assertEquals(19, testTrack.getMinTemperature());
    }

    /**
     * Test of getMaxTemperature method, of class Track.
     */
    @Test
    void testGetMaxTemperature()
    {
        System.out.println("getMaxTemperature");
        assertEquals(21, testTrack.getMaxTemperature());
    }

    /**
     * Test of getAvgTemperature method, of class Track.
     */
    @Test
    void testGetAvgTemperature()
    {
        assertEquals(20, testTrack.getAvgTemperature());
    }

    /**
     * Test of getMaxHeartRate method, of class Track.
     */
    @Test
    void testGetMaxHeartRate()
    {
        System.out.println("getMaxHeartRate");
        assertEquals(81, testTrack.getMaxHeartRate());
    }

    /**
     * Test of getAvgHeartRate method, of class Track.
     */
    @Test
    void testGetAvgHeartRate()
    {
        System.out.println("getAvgHeartRate");
        assertEquals(80, testTrack.getAvgHeartRate());
    }

    /**
     * Test of getMinRespirationRate method, of class Track.
     */
    @Test
    void testGetMinRespirationRate()
    {
        System.out.println("getMinRespirationRate");
        assertEquals(399.0, testTrack.getMinRespirationRate(), 0.001);
    }

    /**
     * Test of getMaxRespirationRate method, of class Track.
     */
    @Test
    void testGetMaxRespirationRate()
    {
        System.out.println("getMaxRespirationRate");
        assertEquals(401.0, testTrack.getMaxRespirationRate(), 0.001);
    }

    /**
     * Test of getAvgRespirationRate method, of class Track.
     */
    @Test
    void testGetAvgRespirationRate()
    {
        System.out.println("getAvgRespirationRate");
        assertEquals(400.0, testTrack.getAvgRespirationRate(), 0.001);
    }

    /**
     * Test of getMaxCadence method, of class Track.
     */
    @Test
    void testGetMaxCadence()
    {
        System.out.println("getMaxCadence");
        assertEquals(201, testTrack.getMaxCadence());
    }

    /**
     * Test of getAvgCadence method, of class Track.
     */
    @Test
    void testGetAvgCadence()
    {
        System.out.println("getAvgCadence");
        assertEquals(200, testTrack.getAvgCadence());
    }

    /**
     * Test of getMaxPower method, of class Track.
     */
    @Test
    void testGetMaxPower()
    {
        System.out.println("getMaxPower");
        assertEquals(301, testTrack.getMaxPower());
    }

    /**
     * Test of getAvgPower method, of class Track.
     */
    @Test
    void testGetAvgPower()
    {
        System.out.println("getAvgPower");
        assertEquals(300, testTrack.getAvgPower());
    }

    /**
     * Test of getAvgStrokeDistance method, of class Track.
     */
    @Test
    void testGetAvgStrokeDistance()
    {
        System.out.println("getAvgStrokeDistance");
        assertEquals(15.0, testTrack.getAvgStrokeDistance(), 0.001);
    }

    /**
     * Test of getTotalCycles method, of class Track.
     */
    @Test
    void testGetTotalCycles()
    {
        System.out.println("getTotalCycles");
        assertEquals(1100, testTrack.getTotalCycles());
    }

    /**
     * Test of getTotalAerobicTrainingEffect method, of class Track.
     */
    @Test
    void testGetTotalAerobicTrainingEffect()
    {
        System.out.println("getTotalAerobicTrainingEffect");
        assertEquals(6.0, testTrack.getTotalAerobicTrainingEffect(), 0.001);
    }

    /**
     * Test of getTotalAnaerobicTrainingEffect method, of class Track.
     */
    @Test
    void testGetTotalAnaerobicTrainingEffect()
    {
        System.out.println("getTotalAnaerobicTrainingEffect");
        assertEquals(1.5, testTrack.getTotalAnaerobicTrainingEffect(), 0.001);
    }

    /**
     * Test of getExerciseLoad method, of class Track.
     */
    @Test
    void testGetExerciseLoad()
    {
        System.out.println("getExerciseLoad");
        assertEquals(600.0, testTrack.getExerciseLoad(), 0.001);
    }

    /**
     * Test of getGrit method, of class Track.
     */
    @Test
    void testGetGrit()
    {
        System.out.println("getGrit");
        assertEquals(35.0, testTrack.getGrit(), 0.001);
    }

    /**
     * Test of getFlow method, of class Track.
     */
    @Test
    void testGetFlow()
    {
        System.out.println("getFlow");
        assertEquals(30.0, testTrack.getFlow(), 0.001);
    }

    /**
     * Test of getCalories method, of class Track.
     */
    @Test
    void testGetCalories()
    {
        System.out.println("getCalories");
        assertEquals(5.0, testTrack.getCalories(), 0.001);
    }

    /**
     * Test of getJumpCount method, of class Track.
     */
    @Test
    void testGetJumpCount()
    {
        System.out.println("getJumpCount");
        assertEquals(5, testTrack.getJumpCount());
    }

    /**
     * Test of getMode method, of class Track.
     */
    @Test
    void testGetMode()
    {
        System.out.println("getMode");
        assertEquals("test", testTrack.getMode());
    }

    /**
     * Test of getStartTime method, of class Track.
     */
    @Test
    void testGetStartTime()
    {
        System.out.println("getStartTime");
        assertEquals("2015-11-30T23:45:59+01:00[UTC+01:00]", testTrack.getStartTime().toString());
    }

    /**
     * Test of getEndTime method, of class Track.
     */
    @Test
    void testGetEndTime()
    {
        System.out.println("getEndTime");
        assertEquals("2015-11-30T23:47:59+01:00[UTC+01:00]", testTrack.getEndTime().toString());
    }

    /**
     * Test of getStartDate method, of class Track.
     */
    @Test
    void testGetStartDate()
    {
        System.out.println("getStartDate");
        assertEquals("20151130", testTrack.getStartDate());
    }

    /**
     * Test of isBehaviourSmoothed method, of class Track.
     */
    @Test
    void testSet_IsBehaviourSmoothed()
    {
        System.out.println("setBehaviourSmoothed isBehaviourSmoothed");
        testTrack.setBehaviourSmoothed(false);
        assertFalse(testTrack.isBehaviourSmoothed());
        testTrack.setBehaviourSmoothed(true);
        assertTrue(testTrack.isBehaviourSmoothed());
    }

    /**
     * Test of isBehaviourCompressed method, of class Track.
     */
    @Test
    void testSet_IsBehaviourCompressed()
    {
        System.out.println("setBehaviourCompressed isBehaviourCompressed");
        testTrack.setBehaviourCompressed(false);
        assertFalse(testTrack.isBehaviourCompressed());
        testTrack.setBehaviourCompressed(true);
        assertTrue(testTrack.isBehaviourCompressed());
    }


    /**
     * Test of getSession method, of class Track.
     */
    @Test
    void testSet_GetSession()
    {
        System.out.println("setSession getSession");
        TrackSession test=new TrackSession();
        testTrack.setSession(test);
        assertEquals(test, testTrack.getSession());
    }

    /**
     * Test of getSegments method, of class Track.
     */
    @Test
    void testGetSegments()
    {
        System.out.println("setSegments getSegments");
        TrackSegmentList segments=new TrackSegmentList();
        testTrack.setSegments(segments);
        assertEquals(segments, testTrack.getSegments());
    }

    /**
     * Test of getWaypoints method, of class Track.
     */
    @Test
    void testSet_GetWaypoints()
    {
        System.out.println("setWaypoints getWaypoints");
        List<Location> wpts=new ArrayList<>();
        testTrack.setWaypoints(wpts);
        assertEquals(wpts, testTrack.getWaypoints());
    }

    /**
     * Test of getFileName method, of class Track.
     */
    @Test
    void testSet_GetFileName()
    {
        System.out.println("setFileName getFileName");
        testTrack.setFileName("tst filename");
        assertEquals("tst filename", testTrack.getFileName());
    }

    /**
     * Test of getDeviceName method, of class Track.
     */
    @Test
    void testGetDeviceName()
    {
        System.out.println("setDeviceName getDeviceName");
        testTrack.setDeviceName("tst devicename");
        assertEquals("tst devicename", testTrack.getDeviceName());
    }

    /**
     * Test of getManufacturer method, of class Track.
     */
    @Test
    void testSet_GetManufacturer()
    {
        System.out.println("setManufacturer getManufacturer");
        testTrack.setManufacturer("tst manuf");
        assertEquals("tst manuf", testTrack.getManufacturer());
    }

    /**
     * Test of getProduct method, of class Track.
     */
    @Test
    void testSet_GetProduct()
    {
        System.out.println("setProduct getProduct");
        testTrack.setProduct("tst product");
        assertEquals("tst product", testTrack.getProduct());
    }

    /**
     * Test of getSerialNumber method, of class Track.
     */
    @Test
    void testSet_GetSerialNumber()
    {
        System.out.println("setSerialNumber getSerialNumber");
        testTrack.setSerialNumber(1234567890L);
        assertEquals(1234567890L, testTrack.getSerialNumber());
    }

    /**
     * Test of getFileType method, of class Track.
     */
    @Test
    void testSet_GetFileType()
    {
        System.out.println("setFileType getFileType");
        testTrack.setFileType("tst file");
        assertEquals("tst file", testTrack.getFileType());
    }

    /**
     * Test of getSoftwareVersion method, of class Track.
     */
    @Test
    void testSet_GetSoftwareVersion()
    {
        System.out.println("setSoftwareVersion getSoftwareVersion");
        testTrack.setSoftwareVersion("tst sw version");
        assertEquals("tst sw version", testTrack.getSoftwareVersion());
    }

    /**
     * Test of getTimeOffset method, of class Track.
     */
    @Test
    void testSet_GetTimeOffset()
    {
        System.out.println("setTimeOffset getTimeOffset");
        testTrack.setTimeOffset(360L);
        assertEquals(360L, testTrack.getTimeOffset());
    }

    /**
     * Test of getDeviceExternalHrBle method, of class Track.
     */
    @Test
    void testSet_GetDeviceExternalHrBle()
    {
        System.out.println("setDeviceExternalHrBle getDeviceExternalHrBle");
        testTrack.setDeviceExternalHrBle("tst hr ble");
        assertEquals("tst hr ble", testTrack.getDeviceExternalHrBle());
    }

    /**
     * Test of getDeviceExternalHrAnt method, of class Track.
     */
    @Test
    void testSet_GetDeviceExternalHrAnt()
    {
        System.out.println("setDeviceExternalHrAnt  getDeviceExternalHrAnt");
        testTrack.setDeviceExternalHrAnt("tst hr ant");
        assertEquals("tst hr ant", testTrack.getDeviceExternalHrAnt());
    }

    /**
     * Test of getDeviceExternal method, of class Track.
     */
    @Test
    void testSet_GetDeviceExternalHr()
    {
        System.out.println("getDeviceExternalHr");
        testTrack.setDeviceExternalHrAnt("tst hr ant");
        testTrack.setDeviceExternalHrBle(null);
        assertEquals("tst hr ant", testTrack.getDeviceExternalHr());
        testTrack.setDeviceExternalHrBle("tst hr ble");
        testTrack.setDeviceExternalHrAnt(null);
        assertEquals("tst hr ble", testTrack.getDeviceExternalHr());
        testTrack.setDeviceExternalHrBle("tst hr ble");
        testTrack.setDeviceExternalHrAnt("tst hr ant");
        assertEquals("tst hr ble", testTrack.getDeviceExternalHr());
    }

    /**
     * Test of getDeviceBarometer method, of class Track.
     */
    @Test
    void testSet_GetDeviceBarometer()
    {
        System.out.println("setDeviceBarometer getDeviceBarometer");
        testTrack.setDeviceBarometer("tst barometer");
        assertEquals("tst barometer", testTrack.getDeviceBarometer());
    }

    /**
     * Test of getDeviceGps method, of class Track.
     */
    @Test
    void testSet_GetDeviceGps()
    {
        System.out.println("setDeviceGps getDeviceGps");
        testTrack.setDeviceGps("tst gps");
        assertEquals("tst gps", testTrack.getDeviceGps());
    }

    /**
     * Test of getCompressionMaxError method, of class Track.
     */
    @Test
    void testSet_GetCompressionMaxError()
    {
        System.out.println("getCompressionMaxError getCompressionMaxError");
        testTrack.setCompressionMaxError(123.0);
        assertEquals(123.0, testTrack.getCompressionMaxError());
    }

    /**
     * Test of getInvalidCoordinates method, of class Track.
     */
    @Test
    void testSet_GetInvalidCoordinates()
    {
        System.out.println("setInvalidCoordinates getInvalidCoordinates");
        testTrack.setInvalidCoordinates(567);
        assertEquals(567, testTrack.getInvalidCoordinates());
    }

    /**
     * Test of getValidCoordinates method, of class Track.
     */
    @Test
    void testSet_GetValidCoordinates()
    {
        System.out.println("setValidCoordinates getValidCoordinates");
        testTrack.setValidCoordinates(568);
        assertEquals(568, testTrack.getValidCoordinates());
    }

    /**
     * Test of getSegmentSource method, of class Track.
     */
    @Test
    void testSet_GetSegmentSource()
    {
        System.out.println("setSegmentSource getSegmentSource");
        testTrack.setSegmentSource("test source");
        assertEquals("test source", testTrack.getSegmentSource());
    }
}
