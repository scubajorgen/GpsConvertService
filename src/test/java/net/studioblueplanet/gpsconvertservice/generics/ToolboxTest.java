/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/JUnit5TestClass.java to edit this template
 */
package net.studioblueplanet.gpsconvertservice.generics;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for Toolbox
 * @author jorgen
 */
class ToolboxTest
{
    /**
     * Test toTimeIntervalString
     */
    @Test
    void testToTimeIntervalString()
    {
        System.out.println("toTimeIntervalString");
        String result=Toolbox.toTimeIntervalString(0);
        assertEquals("0h00'00\"", result);
        
        result=Toolbox.toTimeIntervalString(3661);
        assertEquals("1h01'01\"", result);

        result=Toolbox.toTimeIntervalString(7871);
        assertEquals("2h11'11\"", result);
    }

    /**
     * Test tDateTimeToLocalDateTime()
     * Examples from https://docwiki.embarcadero.com/Libraries/Athens/en/System.TDateTime
     */
    @Test
    void testTDateTimeToLocalDateTime()
    {
        System.out.println("toTimeIntervalString");
        assertEquals("1899-12-30T00:00"     , Toolbox.tDateTimeToLocalDateTime(    0.00).toString());
        assertEquals("1900-01-01T18:00"     , Toolbox.tDateTimeToLocalDateTime(    2.75).toString());
        assertEquals("1899-12-29T06:00"     , Toolbox.tDateTimeToLocalDateTime(   -1.25).toString());
        assertEquals("1996-01-01T00:00"     , Toolbox.tDateTimeToLocalDateTime(35065.0).toString());
        assertEquals("2026-03-27T10:20:45"  , Toolbox.tDateTimeToLocalDateTime(46108.4310785).toString());
        
        // Note: Oziexplorer results in "2026-03-27T10:20:24"; 
        //       they apparently use floor() iso round() when calculating seconds
        assertEquals("2026-03-27T10:20:25"  , Toolbox.tDateTimeToLocalDateTime(46108.4308434).toString()); 
    }
    
}
