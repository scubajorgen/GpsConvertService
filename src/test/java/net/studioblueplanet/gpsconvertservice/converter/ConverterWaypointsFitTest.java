/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/JUnit5TestClass.java to edit this template
 */
package net.studioblueplanet.gpsconvertservice.converter;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import net.studioblueplanet.gpsconvertservice.data.Location;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 *
 * @author jorgen
 */
class ConverterWaypointsFitTest
{
    /**
     * Test of convert method, of class ConverterWaypointsFit.
     * Edge
     */
    @Test
    void testConvert01() throws IOException 
    {
        System.out.println("convert - Garmin Edge");
        File file                       =new File("src/test/resources/Locations.fit");
        byte[] data                     = Files.readAllBytes(file.toPath());
        ConverterWaypointsFit instance  = new ConverterWaypointsFit();
        
        List<Location> result           = instance.convert(data);
        
        assertNotNull(result);
        assertEquals(18                             , result.size());
        Location waypoint=result.get(0);
        assertEquals("2022-02-12T09:17:14Z[UTC]"    , waypoint.getDateTime().toString());
        assertNull(waypoint.getLocalDateTime());
        assertEquals("Location 002"                 , waypoint.getName());
        assertEquals("94"                           , waypoint.getSymbol());
        assertEquals(""                             , waypoint.getDescription());
        assertEquals(13.8                           , waypoint.getElevation()   , 0.001);
        assertEquals(53.012594506144524             , waypoint.getLatitude()    , 0.0000001);
        assertEquals(6.724643586203456              , waypoint.getLongitude()   , 0.0000001);
    }
    
    /**
     * Test of convert method, of class ConverterWaypointsFit.
     * Fenix 7: The Fenix 7 waypoints do not contain datetime field,
     * but contains the datetime in the name as month day hour:minute
     * when they are logged using the watch
     */
    @Test
    void testConvert02() throws IOException 
    {
        System.out.println("convert - Garmin Fenix 7");
        File file                       =new File("src/test/resources/Lctns.fit");
        byte[] data                     = Files.readAllBytes(file.toPath());
        ConverterWaypointsFit instance  = new ConverterWaypointsFit();
        
        List<Location> result           = instance.convert(data);
        
        assertNotNull(result);
        // The Fenix does not fill in the timestamp field
        // If fills the local datetime in the name
        assertEquals(85                             , result.size());
        // Uploaded waypoint
        Location waypoint=result.get(0);
        assertNull(waypoint.getDateTime());
        assertEquals("Tra-2-2-Plane spotters nest"  , waypoint.getName());
        assertEquals(""                             , waypoint.getSymbol());
        assertNull(waypoint.getDescription());
        assertEquals(12607.0                        , waypoint.getElevation(), 0.001);
        assertEquals(28.940999982878566             , waypoint.getLatitude(), 0.0000001);
        assertEquals(-13.606899976730347            , waypoint.getLongitude(), 0.0000001);

        // Waypoint logged with the watch
        waypoint=result.get(84);
        assertNull(waypoint.getDateTime());
        assertEquals("05-03 12:36:00"               , waypoint.getLocalDateTime().format(DateTimeFormatter.ofPattern("MM-dd HH:mm:ss")));
        // To Do: add year test
        assertEquals("May 03 12:36"                 , waypoint.getName());
    }
    
    /**
     * Test of convert method, of class ConverterWaypointsFit.
     * Fenix 7: The Fenix 7 waypoints do not contain datetime field,
     * but contains the datetime in the name as month day hour:minute
     * when they are logged using the watch
     */
    @Test
    void testConvert03() throws IOException 
    {
        System.out.println("convert - Garmin Fenix 7 - 2");
        File file                       =new File("src/test/resources/Lctns_20240925.fit");
        byte[] data                     = Files.readAllBytes(file.toPath());
        ConverterWaypointsFit instance  = new ConverterWaypointsFit();
        
        List<Location> result           = instance.convert(data);
        
        assertNotNull(result);
        // The Fenix does not fill in the timestamp field
        // If fills the local datetime in the name
        assertEquals(21                             , result.size());
        // Uploaded waypoint
        Location waypoint=result.get(0);
        assertNull(waypoint.getDateTime());
        assertEquals("May 26 2011"                  , waypoint.getName());
        assertEquals(""                             , waypoint.getSymbol());
        assertEquals(""                             , waypoint.getDescription());
        assertEquals(2.2                            , waypoint.getElevation(), 0.001);
        assertEquals(54.77620443329215              , waypoint.getLatitude(), 0.0000001);
        assertEquals(10.747656617313623             , waypoint.getLongitude(), 0.0000001);
        assertEquals("05-26 20:11:00"               , waypoint.getLocalDateTime().format(DateTimeFormatter.ofPattern("MM-dd HH:mm:ss")));


        // Waypoint logged with the watch
        waypoint=result.get(20);
        assertNull(waypoint.getDateTime());
        assertEquals("09-29 09:07:00"               , waypoint.getLocalDateTime().format(DateTimeFormatter.ofPattern("MM-dd HH:mm:ss")));
    }
    
    /**
     * Test of convert method, of class ConverterWaypointsFit.
     * Fenix 7: The Fenix 7 waypoints do not contain datetime field,
     * but contains the datetime in the name as month day hour:minute
     * when they are logged using the watch
     */
    @Test
    void setEstimatedEndOfFileTime() throws IOException 
    {
        System.out.println("convert - Garmin Fenix 7 - 2");
        File file                       =new File("src/test/resources/Lctns_20240925.fit");
        byte[] data                     = Files.readAllBytes(file.toPath());
        ConverterWaypointsFit instance  = new ConverterWaypointsFit();
        
        List<Location> result           = instance.convert(data);
        assertEquals(21                                     , result.size());
        
        assertNotNull(result);
        
        Location waypoint=result.get(0);
        assertNull(waypoint.getDateTime());
        assertEquals("May 26 2011"                          , waypoint.getName());
        
        
        LocalDateTime now               =LocalDateTime.now();
        int year                        =now.getYear();
        LocalDateTime expected          =LocalDateTime.parse(String.valueOf(year)+"-05-26T20:11");
        if (now.isBefore(expected))
        {
            expected=expected.minusYears(1);
        }
        assertEquals(expected.toString()                    , waypoint.getLocalDateTime().toString());
        
        // Datetime of last waypoint: 2024-09-29T09:07Z
        instance.setEstimatedEndOfFileTime(ZonedDateTime.parse("2024-09-29T12:15:00Z"), 0);
        result                          = instance.convert(data);
        assertEquals(21                                     , result.size());
        waypoint                        =result.get(0);
        assertEquals("2024-05-26T20:11"                     , waypoint.getLocalDateTime().toString());
        waypoint                        =result.get(5);
        assertEquals("2024-06-06T14:16"                     , waypoint.getLocalDateTime().toString());

        // Datetime of last waypoint: 2024-09-29T09:07 localtime is UTC+3: 2024-09-29T06:08Z
        instance.setEstimatedEndOfFileTime(ZonedDateTime.parse("2024-09-29T06:15:00Z"), 10800);
        result                          = instance.convert(data);
        assertEquals(21                                     , result.size());
        waypoint                        =result.get(0);
        assertEquals("2024-05-26T20:11"                     , waypoint.getLocalDateTime().toString());
        waypoint                        =result.get(20);
        assertEquals("2024-09-29T09:07"                     , waypoint.getLocalDateTime().toString());

        // Datetime of last waypoint: 2024-09-29T09:07Z
        instance.setEstimatedEndOfFileTime(ZonedDateTime.parse("2024-09-29T06:15:00Z"), 0);
        result                          = instance.convert(data);
        assertEquals(21                                     , result.size());
        waypoint                        =result.get(0);
        assertEquals("2024-05-26T20:11"                     , waypoint.getLocalDateTime().toString());
        waypoint                        =result.get(19);
        assertEquals("2024-09-25T18:15"                     , waypoint.getLocalDateTime().toString());
        waypoint                        =result.get(20);
        assertEquals("2023-09-29T09:07"                     , waypoint.getLocalDateTime().toString());

        instance.setEstimatedEndOfFileTime(ZonedDateTime.parse("2024-06-01T00:00:00Z"), 0);
        result                          = instance.convert(data);
        assertEquals(21                                     , result.size());
        waypoint                        =result.get(0);
        assertEquals("2024-05-26T20:11"                     , waypoint.getLocalDateTime().toString());
        waypoint                        =result.get(5);
        assertEquals("2023-06-06T14:16"                     , waypoint.getLocalDateTime().toString());
    }
}
