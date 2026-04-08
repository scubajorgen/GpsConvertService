/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/JUnit5TestClass.java to edit this template
 */
package net.studioblueplanet.gpsconvertservice.generics;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 *
 * @author jorgen
 */
class TimeZoneLookupTest
{
    /**
     * Test of getInstance method, of class TimeZoneLookup.
     */
    @Test
    void testGetInstance()
    {
        System.out.println("getInstance");
        TimeZoneLookup result = TimeZoneLookup.getInstance();
        assertNotNull(result);
        assertEquals(result, TimeZoneLookup.getInstance());

    }

    /**
     * Test of getTimezone method, of class TimeZoneLookup.
     */
    @Test
    void testGetTimezone()
    {
        System.out.println("getTimezone");
        TimeZoneLookup instance=TimeZoneLookup.getInstance();
        assertEquals("Europe/Amsterdam", instance.getTimezone(52.5, 6.5));
        assertEquals("Atlantic/Canary", instance.getTimezone(28.921705, -13.654858));
    }
    
}
