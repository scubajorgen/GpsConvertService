/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package net.studioblueplanet.gpsconvertservice.generics;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.web.client.RestClient;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatusCode;

/**
 * This class contains functionality for looking up the timezone based on a
 * GPS coordinate [lat, lon]. It uses a public internet service.
 * @author jorgen
 */
public class TimeZoneLookup
{
    private static final Logger   LOGGER                  = LogManager.getLogger(TimeZoneLookup.class);
    private static TimeZoneLookup theInstance;
    
    private TimeZoneLookup()
    {
    }
    
    /**
     * Get the one and only instance of this class (singleton)
     * @return The instance 
     */
    public static TimeZoneLookup getInstance()
    {
        if (theInstance==null)
        {
            theInstance=new TimeZoneLookup();
            LOGGER.info("Instance created");
        }
        return theInstance;
    }
    
    /**
     * Request timezone based on [lat, lon]
     * @param lat Latitude in degrees
     * @param lon Longitude in degrees
     * @return Timezone as string like "Europe/Amsterdam", null on fail
     */
    public String getTimezone(Double lat, Double lon)
    {
        String timezone=null;

        String url="https://api.wheretheiss.at/v1/coordinates";
        RestClient client = RestClient.builder()
            .baseUrl(url)
            .build();

        LOGGER.info("Requesting timezone based on [{}, {}] from {}", lat, lon, url);
        ResponseEntity<TimeZoneResponse> response=client.get()
                                                    .uri("/"+lat+","+lon)
                                                    .retrieve()
                                                    .toEntity(TimeZoneResponse.class);
        if (response.getStatusCode()==HttpStatusCode.valueOf(200))
        {
            TimeZoneResponse body=response.getBody();
            if (body!=null)
            {
                timezone=body.getTimezoneId();
                LOGGER.info("Timezone returned: {}", timezone);
            }
        }
        return timezone;
    }
}
