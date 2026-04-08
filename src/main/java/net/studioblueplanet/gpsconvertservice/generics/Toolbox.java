/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package net.studioblueplanet.gpsconvertservice.generics;

import java.time.LocalDateTime;

/**
 * Toolbox, generic functions that may be used throughout the software. 
 * @author jorgen
 */
public class Toolbox
{
    /**
     * Private constructor to prevent this class from instantiation
     */
    private Toolbox()
    {
    }

    /**
     * Converts seconds to the format 99h99'99"
     * @param intervalInSeconds Seconds to convert
     * @return The formatted string
     */
    public static String toTimeIntervalString(long intervalInSeconds)
    {
      String intervalString;
      long hours;
      long minutes;
      long seconds;

      hours   =intervalInSeconds/3600L;
      minutes =(intervalInSeconds-hours*3600)/60;
      seconds =(intervalInSeconds-hours*3600-minutes*60);

      intervalString=String.format("%dh%02d'%02d\"", hours, minutes, seconds);
      return intervalString;
    }
    
    /**
     * Converts Delphi TDateTime to LocalDateTime. TDateTime does not assume
     * a timezone, so a LocalDateTime is returned; it is up to the user to
     * accompany a time zone to it.
     * @param tDateTime The Delphi time; this is a double; integer part
     *                  are days with respect to 30-12-1899, fraction is day fraction
     * @return LocalDateTime corresponding to the Delphi
     */
    public static LocalDateTime tDateTimeToLocalDateTime(Double tDateTime)
    {
        LocalDateTime time=LocalDateTime.of(1899, 12, 30, 0, 0, 0);
        int days    =tDateTime.intValue();
        int seconds =(int)Math.abs(Math.round((tDateTime-days)*24*3600));
        
        time=time.plusDays(days);
        time=time.plusSeconds(seconds);
        
        return time;
    }
}