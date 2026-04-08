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
import net.studioblueplanet.gpsconvertservice.data.TrackSegment;
import net.studioblueplanet.gpsconvertservice.data.Location;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 *
 * @author jorgen
 */
class GpxReaderTest
{
    /**
     * Test of getInstance method, of class GpxReader.
     */
    @Test
    void testGetInstance()
    {
        System.out.println("getInstance");
        GpxReader result = GpxReader.getInstance();
        assertNotNull(result);
    }

    /**
     * Test of readWaypointsFromData method, of class GpxReader.
     */
    @Test
    void testReadWaypointsFromData() throws IOException
    {
        System.out.println("readRouteFromFile - Waypoints GPSMAP");

        GpxReader instance      = GpxReader.getInstance();

        File file               =new File("src/test/resources/Waypoints_2025-01-10.gpx");
        byte[] gpxData          =Files.readAllBytes(file.toPath());
        List<Location> result   = instance.readWaypointsFromData(gpxData);
        assertNotNull(result);
        assertEquals(3, result.size());
        Location wpt            =result.get(0);
        assertEquals("2025-01-10T12:53:26Z" , wpt.getDateTime().toString());
        assertEquals("0001"                 , wpt.getName());
        assertEquals("Flag, Blue"           , wpt.getSymbol());
        assertEquals(53.012683              , wpt.getLatitude(), 0.0000001);
        assertEquals( 6.724983              , wpt.getLongitude(), 0.0000001);
        assertEquals( 15.81                 , wpt.getElevation(), 0.01);

        file                    =new File("src/test/resources/20260326_GPSMAP66_waypoints.gpx");
        gpxData                 =Files.readAllBytes(file.toPath());
        result                  = instance.readWaypointsFromData(gpxData);
        assertNotNull(result);
        assertEquals(4, result.size());
    }

    /**
     * Test of readRouteFromData method, of class GpxReader.
     */
    @Test
    void testReadRouteFromData() throws IOException
    {
        System.out.println("readRouteFromFile - Waypoints GPSMAP");
        File file                   =new File("src/test/resources/activity_22261617203.gpx");
        byte[] gpxData              = Files.readAllBytes(file.toPath());
        GpxReader instance          = GpxReader.getInstance();

        Track result = instance.readRouteFromData(gpxData);
        assertNotNull(result);
        
        List<TrackSegment> segments =result.getSegmentList();
        assertEquals(1                      , segments.size());
        // To do: validate trackpoint
        
        
        List<Location> wpts=result.getWaypoints();
        assertEquals(0, wpts.size());
    }
    
    
}
