/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/JUnit5TestClass.java to edit this template
 */
package net.studioblueplanet.gpsconvertservice.data;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import net.studioblueplanet.gpsconvertservice.data.TrackPoint.TrackPointBuilder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 *
 * @author jorgen
 */
class TrackSegmentListTest
{
    private static TrackSegmentList     instance;
    private static ZoneId               zone; 
    private static TrackPoint           point00;
    private static TrackPoint           point01;
    private static TrackPoint           point02;
    private static TrackPoint           point03;
    private static TrackPoint           point10;
    private static TrackPoint           point11;
    private static TrackPoint           point12;
    private static TrackSegment         segment0;
    private static TrackSegment         segment1;
    
    @BeforeEach
    void setUp()
    {
        instance                        =new TrackSegmentList();   
        
        zone                    =ZoneId.of("UTC");
        ZonedDateTime pointTime =ZonedDateTime.of(2025, 3, 11, 1, 0, 0, 0, zone);
        TrackPointBuilder b     =new TrackPointBuilder(52.0, 6.0).dateTime(pointTime);
        b.speed(5.0);
        b.gpsAccuracy(500);
        point00                 =b.build();
        
        pointTime               =ZonedDateTime.of(2025, 3, 11, 1, 0, 1, 0, zone);
        b                       =new TrackPointBuilder(52.1, 6.0).dateTime(pointTime);
        b.speed(5.0);
        b.gpsAccuracy(500);
        point01                 =b.build();

        pointTime               =ZonedDateTime.of(2025, 3, 11, 1, 0, 2, 0, zone);
        b                       =new TrackPointBuilder(52.2, 6.0).dateTime(pointTime);
        b.speed(5.0);
        b.gpsAccuracy(500);
        point02                 =b.build();        

        pointTime               =ZonedDateTime.of(2025, 3, 11, 1, 0, 3, 0, zone);
        b                       =new TrackPointBuilder(52.2, 6.1).dateTime(pointTime);
        b.speed(5.0);
        b.gpsAccuracy(500);
        point03                 =b.build();        
        
        ZonedDateTime start     =ZonedDateTime.of(2025, 3, 11, 1, 0, 0, 0, zone);
        ZonedDateTime end       =ZonedDateTime.of(2025, 3, 11, 1, 0, 4, 0, zone);
        segment0                =new TrackSegment(start, end);        
        
        pointTime               =ZonedDateTime.of(2025, 3, 11, 2, 0, 0, 0, zone);
        b                       =new TrackPointBuilder(52.2, 6.1).dateTime(pointTime);
        point10                 =b.build();        
        
        pointTime               =ZonedDateTime.of(2025, 3, 11, 2, 0, 1, 0, zone);
        b                       =new TrackPointBuilder(52.2, 6.1).dateTime(pointTime);
        point11                 =b.build();        
        
        pointTime               =ZonedDateTime.of(2025, 3, 11, 2, 0, 2, 0, zone);
        b                       =new TrackPointBuilder(52.2, 6.1).dateTime(pointTime);
        point12                 =b.build();        
        
        start                   =ZonedDateTime.of(2025, 3, 11, 2, 0, 0, 0, zone);
        end                     =ZonedDateTime.of(2025, 3, 11, 2, 0, 2, 0, zone);
        segment1                =new TrackSegment(start, end);
    }

    /**
     * Test of sortSegments method, of class TrackSegmentList.
     */
    @Test
    void testSortSegments()
    {
        System.out.println("sortSegments");
        
        instance.add(segment0);
        segment0.addTrackPoint(point02);
        segment0.addTrackPoint(point03);
        segment0.addTrackPoint(point00);
        segment0.addTrackPoint(point01);
        
        assertEquals(point02, instance.get(0).getTrackPoint(0));
        assertEquals(point03, instance.get(0).getTrackPoint(1));
        assertEquals(point00, instance.get(0).getTrackPoint(2));
        assertEquals(point01, instance.get(0).getTrackPoint(3));

        instance.sortSegments();
        
        assertEquals(point00, instance.get(0).getTrackPoint(0));
        assertEquals(point01, instance.get(0).getTrackPoint(1));
        assertEquals(point02, instance.get(0).getTrackPoint(2));
        assertEquals(point03, instance.get(0).getTrackPoint(3));
    }

    /**
     * Test of smoothSegments method, of class TrackSegmentList.
     */
    @Test
    void testSmoothSegments()
    {
        System.out.println("smoothSegments");
        instance.add(segment0);
        segment0.addTrackPoint(point00);
        segment0.addTrackPoint(point01);
        segment0.addTrackPoint(point02);
        segment0.addTrackPoint(point03);

        instance.setBehaviour(false, false);
        TrackPoint p=instance.get(0).getTrackPoint(0);
        assertEquals(52.0, p.getLatitude(), 0.0000001);
        assertEquals( 6.0, p.getLongitude(), 0.0000001);
        p=instance.get(0).getTrackPoint(1);
        assertEquals(52.1, p.getLatitude(), 0.0000001);
        assertEquals( 6.0, p.getLongitude(), 0.0000001);
        
        instance.setBehaviour(true, false);
        p=instance.get(0).getTrackPoint(0);
        assertNull(p);
        instance.smoothSegments();
        instance.setBehaviour(true, false);
        p=instance.get(0).getTrackPoint(0);
        assertEquals(52.0, p.getLatitude(), 0.0000001);
        assertEquals( 6.0, p.getLongitude(), 0.0000001);
        p=instance.get(0).getTrackPoint(1);
        assertEquals(52.05555471049411, p.getLatitude(), 0.0000001);
        assertEquals( 6.0, p.getLongitude(), 0.0000001);
    }

    /**
     * Test of compressTrackSegments method, of class TrackSegmentList.
     */
    @Test
    void testCompressTrackSegments()
    {
        System.out.println("compressTrackSegments");
        instance.add(segment0);
        segment0.addTrackPoint(point00);
        segment0.addTrackPoint(point01);
        segment0.addTrackPoint(point02);
        segment0.addTrackPoint(point03);
        instance.compressTrackSegments(1.0);
        assertEquals(3, instance.get(0).getNumberOfTrackPointsCompressed());
        instance.setBehaviour(false, true);
        assertEquals(3, instance.get(0).getTrackPoints().size());
        
    }

    /**
     * Test of clear method, of class TrackSegmentList.
     */
    @Test
    void testClear()
    {
        System.out.println("clear");
        instance.add(segment0);
        segment0.addTrackPoint(point00);
        segment0.addTrackPoint(point01);
        segment0.addTrackPoint(point02);
        segment0.addTrackPoint(point03);
        assertFalse(instance.isEmpty());
        instance.clear();
        assertTrue(instance.isEmpty());
    }

    /**
     * Test of getTimedTime method, of class TrackSegmentList.
     */
    @Test
    void testGetTimedTime()
    {
        System.out.println("getTimedTime");
        instance.add(segment0);
        segment0.addTrackPoint(point00);
        segment0.addTrackPoint(point01);
        segment0.addTrackPoint(point02);
        assertEquals(4, instance.getTimedTime());
        // add another two segment of 4+2 seconds
        instance.add(segment1);
        assertEquals(6, instance.getTimedTime());
    }}
