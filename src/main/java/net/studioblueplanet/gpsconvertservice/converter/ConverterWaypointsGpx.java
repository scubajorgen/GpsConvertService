/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package net.studioblueplanet.gpsconvertservice.converter;

import java.util.List;
import net.studioblueplanet.gpsconvertservice.data.Location;

/**
 * Waypoint converter; converts a GPX file {@code <wpt>} to a list of Locations
 * @author jorgen
 */
public class ConverterWaypointsGpx implements ConverterWaypoints
{
    /**
     * Read waypoints from GPX file, from {@code <wpt>} tags
     * @param data Byte data representing a GPX file
     * @return The list of Waypoints; empty list if no waypoints available.
     */
    @Override
    public List<Location> convert(byte[] data)
    {
        GpxReader reader=GpxReader.getInstance();
        return reader.readWaypointsFromData(data);
    }
}
