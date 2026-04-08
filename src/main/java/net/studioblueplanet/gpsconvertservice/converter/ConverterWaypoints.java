/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package net.studioblueplanet.gpsconvertservice.converter;

import java.util.List;
import net.studioblueplanet.gpsconvertservice.data.Location;

/**
 * Waypoint converter interface; defines the method that a Waypoint converter must
 * implement
 * @author jorgen
 */
public interface ConverterWaypoints
{
    /**
     * This method converts the data given into a list of Locations
     * @param data The data, usually a file contents
     * @return List of location
     */
   public List<Location> convert(byte[] data); 
}
