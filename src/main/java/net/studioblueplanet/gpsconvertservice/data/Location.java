/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package net.studioblueplanet.gpsconvertservice.data;

import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * This class represents a Location or Waypoint (like POIs, logged waypoints, ...)
 * @author Jorgen
 */
public class Location
{
    private static final Logger LOGGER = LogManager.getLogger(Location.class);
    private ZonedDateTime       dateTime;
    private final LocalDateTime localDateTime;
    private final Double	latitude;
    private final Double	longitude;
    private final Double 	elevation;
    private final String 	name;
    private final String 	description;
    private final String   	symbol;    
    
    /**
     * Constructor creating a location/waypoint
     * @param name Name of the location
     * @param description Description of the location
     * @param localDateTime Datetime of logging the waypoint, if no timezone is known
     * @param dateTime Datetime, including timezone
     * @param lat Latitude in degrees
     * @param lon Longitude in degrees
     * @param ele Elevation in meter
     * @param symbol Symbol reference, as string
     */
    public Location(String name, String description, LocalDateTime localDateTime, ZonedDateTime dateTime, double lat, double lon, double ele, String symbol)
    {
        this.latitude  		=lat;
        this.longitude          =lon;
        this.elevation          =ele;
        this.name               =name;
        this.description        =description;
        this.dateTime           =dateTime;
        this.localDateTime      =localDateTime;
        this.symbol             =symbol;
        
    }
    
    public String getName()
    {
        return name;
    }
    
    public String getDescription()
    {
        return description;
    }
        
    public ZonedDateTime getDateTime()
    {
        return dateTime;
    }
   
    
    public LocalDateTime getLocalDateTime()
    {
        return localDateTime;
    }

    public void setDateTime(ZonedDateTime dateTime)
    {
        this.dateTime = dateTime;
    }
    
    public Double getLatitude()
    {
        return latitude;
    }
    
    public Double getLongitude()
    {
        return longitude;
    }

    public Double getElevation()
    {
        return elevation;
    }
    
    public String getSymbol()
    {
        return symbol;
    }

}
