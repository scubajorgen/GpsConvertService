/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/JUnit5TestClass.java to edit this template
 */
package net.studioblueplanet.gpsconvertservice.converter;

import java.util.List;
import net.studioblueplanet.gpsconvertservice.data.TrackPoint;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 *
 * @author jorgen
 */
class TrackSmootherTest
{
    private TrackSmoother instance;

    @BeforeEach
    void setUp()
    {
        instance=TrackSmoother.getInstance();
    }
    /**
     * Test of getInstance method, of class TrackSmoother.
     */
    @Test
    void testGetInstance()
    {
        System.out.println("getInstance");
        assertNotNull(instance);
        assertEquals(instance, TrackSmoother.getInstance());
    }

    /**
     * Test of smoothSegment method, of class TrackSmoother.
     */
    @Test
    void testSmoothSegment()
    {
        System.out.println("smoothSegment");
        
        // We create a segment of 14 points, at 9 sec interval; speed is about 22 km/h = 6 m/s
        // The segment contains a straight angle
        // Accuracy is 5000 cm
        List<TrackPoint> segmentTrackPoints =TestTrack.testPoints();
        
        List<TrackPoint> smoothedSegment    =instance.smoothSegment(segmentTrackPoints);

        System.out.println("Original:");
        for (TrackPoint sp : segmentTrackPoints)
        {
            System.out.println(sp.getLatitude()+", "+sp.getLongitude());
        }
        System.out.println("Smoothed:");
        for (TrackPoint sp : smoothedSegment)
        {
            System.out.println(sp.getLatitude()+", "+sp.getLongitude());
        }
        assertEquals(53.012562, smoothedSegment.get(0).getLatitude(), 0.000001);    // First point is original
        assertEquals(6.725073 , smoothedSegment.get(0).getLongitude(), 0.000001);
        assertEquals(53.012829, smoothedSegment.get(13).getLatitude(), 0.000001);   // Last smoothed point
        assertEquals(6.719117 , smoothedSegment.get(13).getLongitude(), 0.000001);
    }
    
}
