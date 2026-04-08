/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/JUnit5TestClass.java to edit this template
 */
package net.studioblueplanet.gpsconvertservice.data;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 *
 * @author jorgen
 */
class LocationTest
{
    private static Location instance;
    
    @BeforeAll
    static void setUpClass()
    {
        ZonedDateTime dateTime;
        
        dateTime=ZonedDateTime.of(2022, 5, 5, 8, 46, 57, 0, ZoneId.of("UTC"));
        instance=new Location("name", "description", null, dateTime, 53.6, 6.5, 10.0, "3");
    }

    /**
     * Test of getName method, of class Location.
     */
    @Test
    void testGetName()
    {
        System.out.println("getName");
        assertEquals("name", instance.getName());
    }

    /**
     * Test of getDescription method, of class Location.
     */
    @Test
    void testGetDescription()
    {
        System.out.println("getDescription");
        assertEquals("description", instance.getDescription());
    }

    /**
     * Test of getDateTime method, of class Location.
     */
    @Test
    void testGetDateTime()
    {
        System.out.println("getDateTime");
        assertEquals("2022-05-05 08:46:57", instance.getDateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd hh:mm:ss")));
    }

    /**
     * Test of getLatitude method, of class Location.
     */
    @Test
    void testGetLatitude()
    {
        System.out.println("getLatitude");
        assertEquals(53.6, instance.getLatitude(), 0.0000001);
    }

    /**
     * Test of getLongitude method, of class Location.
     */
    @Test
    void testGetLongitude()
    {
        System.out.println("getLongitude");
        assertEquals(6.5, instance.getLongitude(), 0.0000001);
    }

    /**
     * Test of getElevation method, of class Location.
     */
    @Test
    void testGetElevation()
    {
        System.out.println("getElevation");
        assertEquals(10.0, instance.getElevation(),0.0000001);
    }

    /**
     * Test of getSymbol method, of class Location.
     */
    @Test
    void testGetSymbol()
    {
        System.out.println("getSymbol");
        assertEquals("3", instance.getSymbol());
    }
}
