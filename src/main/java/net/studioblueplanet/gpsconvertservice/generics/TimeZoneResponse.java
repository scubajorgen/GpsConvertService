/*

 */
package net.studioblueplanet.gpsconvertservice.generics;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Class represents the response of https://api.wheretheiss.at/v1/coordinates/[lat],[lon]
 * @author jorgen
 */
public class TimeZoneResponse
{
    private Double latitude;
    private Double longitude;
    @JsonProperty("timezone_id")
    private String timezoneId;
    private Integer offset;
    @JsonProperty("country_code")
    private String countryCode;
    @JsonProperty("map_url")
    private String mapUrl;
    
    public Double getLatitude()
    {
        return latitude;
    }

    public void setLatitude(Double latitude)
    {
        this.latitude = latitude;
    }

    public Double getLongitude()
    {
        return longitude;
    }

    public void setLongitude(Double longitude)
    {
        this.longitude = longitude;
    }

    public String getTimezoneId()
    {
        return timezoneId;
    }

    public void setTimezoneId(String timezoneId)
    {
        this.timezoneId = timezoneId;
    }

    public Integer getOffset()
    {
        return offset;
    }

    public void setOffset(Integer offset)
    {
        this.offset = offset;
    }

    public String getCountryCode()
    {
        return countryCode;
    }

    public void setCountryCode(String countryCode)
    {
        this.countryCode = countryCode;
    }

    public String getMapUrl()
    {
        return mapUrl;
    }

    public void setMapUrl(String mapUrl)
    {
        this.mapUrl = mapUrl;
    }
    
    
    
}
