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
import net.studioblueplanet.gpsconvertservice.data.TrackSegment;
import net.studioblueplanet.gpsconvertservice.generics.TimeZoneLookup;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.any;
import org.mockito.MockedStatic;
import static org.mockito.Mockito.mockStatic;


/**
 *
 * @author jorgen
 */
class ConverterTrackOziTest
{
    /**
     * Test of convert method, of class ConverterTrackOzi.
     */
    @Test
    void testConvert() throws IOException
    {
        System.out.println("convert - single segment");

        // We are going to mock the timezone lookup to prevent web calls
        TimeZoneLookup tzl = mock(TimeZoneLookup.class);
        try (MockedStatic<TimeZoneLookup> tzlMock = mockStatic(TimeZoneLookup.class)) 
        {
            tzlMock.when(TimeZoneLookup::getInstance).thenReturn(tzl);
            when(tzl.getTimezone(any(), any())).thenReturn("Europe/Amsterdam");

            File file                       =new File("src/test/resources/20251206_ozi_track.plt");
            byte[] data                     = Files.readAllBytes(file.toPath());
            ConverterTrackOzi instance      = new ConverterTrackOzi();

            Track result = instance.convert("testDevice"                , "20251206_ozi_track.plt", data);
            assertNotNull(result);
            assertEquals("OziCE Track Log File"                         , result.getDescription());
            List<TrackSegment> segments     =result.getSegmentList();
            assertEquals(1                                              , segments.size());
            assertEquals(575                                            , segments.get(0).getNumberOfTrackPoints());
            TrackPoint point= segments.get(0).getTrackPoint(0);
            assertEquals("2025-12-06T14:17:22+01:00[Europe/Amsterdam]"  , point.getDateTime().toString());
            assertEquals(52.950432                                      , point.getLatitude(), 0.0000001);
            assertEquals(6.745354                                       , point.getLongitude(), 0.0000001);
            assertEquals(-71.3                                          , point.getElevation(), 0.001);

            assertEquals("2025-12-06T14:17:22+01:00[Europe/Amsterdam]"  ,result.getStartTime().toString());
            assertEquals("2025-12-06T15:50:05+01:00[Europe/Amsterdam]"  ,result.getEndTime().toString());
        }
    }
   
    /**
     * Test of convert method, of class ConverterTrackOzi, track with 2 segments
     */
    @Test
    void testConvertTwoSegments() throws IOException
    {
        System.out.println("convert - single segment");

        // We are going to mock the timezone lookup to prevent web calls
        TimeZoneLookup tzl = mock(TimeZoneLookup.class);
        try (MockedStatic<TimeZoneLookup> tzlMock = mockStatic(TimeZoneLookup.class)) 
        {
            tzlMock.when(TimeZoneLookup::getInstance).thenReturn(tzl);
            when(tzl.getTimezone(any(), any())).thenReturn("Europe/Moscow");

            File file                       =new File("src/test/resources/20260327_ozi_track_twosegments.plt");
            byte[] data                     = Files.readAllBytes(file.toPath());
            ConverterTrackOzi instance      = new ConverterTrackOzi();

            Track result = instance.convert("testDevice"                , "20251206_ozi_track_tosegments.plt", data);
            assertNotNull(result);
            assertEquals("Two Segments"                                 , result.getDescription());
            List<TrackSegment> segments     =result.getSegmentList();
            assertEquals(2                                              , segments.size());
            assertEquals(8                                              , segments.get(0).getNumberOfTrackPoints());
            assertEquals(4                                              , segments.get(1).getNumberOfTrackPoints());
            TrackPoint point= segments.get(1).getTrackPoint(3);
            assertEquals("2026-03-27T13:20:45+03:00[Europe/Moscow]"     , point.getDateTime().toString());
            assertEquals(52.766091                                      , point.getLatitude(), 0.0000001);
            assertEquals( 6.740711                                      , point.getLongitude(), 0.0000001);
            assertNull(point.getElevation());

            // Note: Oziexplorer results in "2026-03-27T13:20:24"; 
            //       they apparently use floor() iso round() when calculating seconds
            assertEquals("2026-03-27T13:20:25+03:00[Europe/Moscow]"     ,result.getStartTime().toString());
            assertEquals("2026-03-27T13:20:45+03:00[Europe/Moscow]"     ,result.getEndTime().toString());
        }
    }
   
    /**
     * Test of convert method, of class ConverterTrackOzi, version 2.0.
     */
    @Test
    void testConvertTwoV2() throws IOException
    {
        System.out.println("convert - single segment");

        // We are going to mock the timezone lookup to prevent web calls
        TimeZoneLookup tzl = mock(TimeZoneLookup.class);
        try (MockedStatic<TimeZoneLookup> tzlMock = mockStatic(TimeZoneLookup.class)) 
        {
            tzlMock.when(TimeZoneLookup::getInstance).thenReturn(tzl);
            when(tzl.getTimezone(any(), any())).thenReturn("Europe/Amsterdam");

            File file                       =new File("src/test/resources/20251206_ozi_track_v2.0.plt");
            byte[] data                     = Files.readAllBytes(file.toPath());
            ConverterTrackOzi instance      = new ConverterTrackOzi();

            Track result = instance.convert("testDevice"                , "20251206_ozi_track_v2.0.plt", data);
            assertNotNull(result);
            assertEquals("OziCE Track Log File"                         , result.getDescription());
            List<TrackSegment> segments     =result.getSegmentList();
            assertEquals(1                                              , segments.size());
            assertEquals(598                                            , segments.get(0).getNumberOfTrackPoints());
            TrackPoint point= segments.get(0).getTrackPoint(3);
            assertEquals("2025-12-06T14:17:50+01:00[Europe/Amsterdam]"  , point.getDateTime().toString());
            assertEquals(52.9505466                                     , point.getLatitude(), 0.0000001);
            assertEquals( 6.7455089                                     , point.getLongitude(), 0.0000001);
            assertEquals(35.4                                           , point.getElevation(), 0.001);
        }
    }
}
