/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package net.studioblueplanet.gpsconvertservice.controller;

import java.util.Base64;

/**
 * This file represents the payload in the REST request, ecoded as JSON
 * @author jorgen
 */
public class Payload
{
    private String  fileReference;          // File reference, usually the fileaname
    private String  deviceReference;        // GPS device reference, usualy the name
    private Double  compressionMaxError;    // Compression max error, in m
    private Double  smoothingAccuracy;      // Smoothing accuracy in m
    private Boolean smoothingEnabled;       // Indicates whether smoothing must be applied
    private Boolean compressionEnabled;     // Indicated whether compression must be applied
    private String  trackType;              // type of the payload: fit, ozi, gpx
    private String  trackData;              // The track data, BASE64 encoded
    private String  waypointsType;          // Type of the waypoints payload: fit, gpx
    private String  waypointsData;          // The waypoints data, BASE64 encoded

    /**
     * Default constuctor
     */
    public Payload()
    {
        // Nothing to be done by default
    }
    
    public String getTrackType()
    {
        return trackType;
    }

    public void setTrackType(String trackType)
    {
        this.trackType = trackType;
    }

    public String getFileReference()
    {
        return fileReference;
    }

    public void setFileReference(String fileReference)
    {
        this.fileReference = fileReference;
    }

    public String getDeviceReference()
    {
        return deviceReference;
    }

    public void setDeviceReference(String deviceReference)
    {
        this.deviceReference = deviceReference;
    }

    public Double getCompressionMaxError()
    {
        return compressionMaxError;
    }

    public void setCompressionMaxError(Double compressionMaxError)
    {
        this.compressionMaxError = compressionMaxError;
    }

    public Double getSmoothingAccuracy()
    {
        return smoothingAccuracy;
    }

    public void setSmoothingAccuracy(Double smoothingAccuracy)
    {
        this.smoothingAccuracy = smoothingAccuracy;
    }

    public Boolean getSmoothingEnabled()
    {
        return smoothingEnabled;
    }

    public void setSmoothingEnabled(Boolean smoothingEnabled)
    {
        this.smoothingEnabled = smoothingEnabled;
    }

    public Boolean getCompressionEnabled()
    {
        return compressionEnabled;
    }

    public void setCompressionEnabled(Boolean compressionEnabled)
    {
        this.compressionEnabled = compressionEnabled;
    }

    public String getTrackData()
    {
        return trackData;
    }

    public byte[] getDecodedTrackData()
    {
        return Base64.getDecoder().decode(trackData);
    }

    public void setTrackData(String trackData)
    {
        this.trackData = trackData;
    }

    public String getWaypointsType()
    {
        return waypointsType;
    }

    public void setWaypointsType(String waypointsType)
    {
        this.waypointsType = waypointsType;
    }

    public String getWaypointsData()
    {
        return waypointsData;
    }

    public void setWaypointsData(String waypointsData)
    {
        this.waypointsData = waypointsData;
    }

    public byte[] getDecodedWaypointsData()
    {
        return Base64.getDecoder().decode(waypointsData);
    }
}
