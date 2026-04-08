/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package net.studioblueplanet.gpsconvertservice.converter;

import net.studioblueplanet.gpsconvertservice.data.Track;

/**
 * This abstract class defines the main Track Converter methods
 * @author jorgen
 */
public abstract class ConverterTrack
{
    protected Double                          compressionMaxError;
    protected Double                          smoothingAccuracy;

    /**
     * This method converts the data given into a Track instance
     * @param deviceReference Reference of the recording device
     * @param fileReference Reference of the data, e.g. orginal filename
     * @param data Data representing an activity or Track
     * @return A Track instance
     */
    public abstract Track convert(String deviceReference, String fileReference, byte[] data);

    /**
     * Compression is the process of reducing the number of 
     * track points (if three points are on a line, the middle point can be
     * omitted without information loss). This method sets the Compression max 
     * error value.
     * @param compressionMaxError  Maximum allowed error in m
     */
    public void setCompressionMaxError(Double compressionMaxError)
    {
        this.compressionMaxError = compressionMaxError;
    }

    /**
     * Smoothing is the process of making the track more smooth.
     * @param smoothingAccuracy Accuracy value in m
     */
    public void setSmoothingAccuracy(Double smoothingAccuracy)
    {
        this.smoothingAccuracy = smoothingAccuracy;
    }
}
