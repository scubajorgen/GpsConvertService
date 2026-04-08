/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package net.studioblueplanet.gpsconvertservice.data;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.ZonedDateTime;
import java.time.ZoneId;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
/**
 * This class represents a track point. This usually is a logged point by the GPS.
 * @author Jorgen
 */
@JsonInclude(Include.NON_NULL)
public class TrackPoint implements Comparable<TrackPoint>
{
public static class TrackPointBuilder
{
    private ZonedDateTime       dateTime;
    private Double              latitude;         // degree
    private Double              longitude;        // degree
    private Double              elevation;        // m
    private Double              speed;            // m/s
    private Double              distance;         // m
    private Integer             temperature;      // deg C
    private Integer             heartrate;        // bpm
    private Double              respirationrate;  // breaths/min
    private Integer             ehpe;             // cm
    private Integer             stamina;          // Garmin Stamina in %
    private Integer             staminaPotential; // Garmin Stamina in %
    private Integer             unknown;

    private Integer             gpsAccuracy;      // cm - used for smoothing
    
    public TrackPointBuilder(double lat, double lon)
    {
        this.latitude=lat;
        this.longitude=lon;
    }
    
    public TrackPointBuilder dateTime(ZonedDateTime dateTime)
    {
        this.dateTime=dateTime;
        return this;
    }
    
    public TrackPointBuilder elevation(Double elevation)
    {
        this.elevation=elevation;
        return this;
    }

    public TrackPointBuilder temperature(int temperature)
    {
        this.temperature=temperature;
        return this;
    }

    public TrackPointBuilder heartrate(int heartrate)
    {
        this.heartrate=heartrate;
        return this;
    }

    public TrackPointBuilder respirationrate(double respirationrate)
    {
        this.respirationrate=respirationrate;
        return this;
    }

    public TrackPointBuilder distance(Double distance)
    {
        this.distance=distance;
        return this;
    }

    public TrackPointBuilder speed(Double speed)
    {
        this.speed=speed;
        return this;
    }

    public TrackPointBuilder gpsAccuracy(Integer gpsAccuracy)
    {
        this.gpsAccuracy=gpsAccuracy;
        return this;
    }

    public TrackPointBuilder ehpe(Integer ehpe)
    {
        this.ehpe=ehpe;
        return this;
    }

    public TrackPointBuilder stamina(Integer stamina)
    {
        this.stamina=stamina;
        return this;
    }

    public TrackPointBuilder staminaPotential(Integer staminaPotential)
    {
        this.staminaPotential=staminaPotential;
        return this;
    }

    public TrackPointBuilder unknown(Integer unknown)
    {
        this.unknown=unknown;
        return this;
    }

    public TrackPoint build() 
    {
        return new TrackPoint(this);
    }
}

    private final static Logger LOGGER = LogManager.getLogger(TrackPoint.class);
    private ZonedDateTime       dateTime;
    private Double              latitude;         // degree
    private Double              longitude;        // degree
    private Double              elevation;        // m
    private Double              speed;            // m/s
    private Double              distance;         // m
    private Integer             temperature;      // deg C
    private Integer             heartrate;        // bpm
    private Double              respirationrate;  // breaths/min
    private Integer             ehpe;             // cm
    private Integer             stamina;          // Garmin Stamina in %
    private Integer             staminaPotential; // Garmin Stamina in %
    private Integer             gpsAccuracy;      // cm - used for smoothing
    private Integer             unknown;          // to be found out what it is...
    
    private TrackPoint()
    {
        
    }
    
    private TrackPoint(TrackPointBuilder b)
    {
        this.dateTime           =b.dateTime;
        this.latitude           =b.latitude;
        this.longitude          =b.longitude;
        this.elevation          =b.elevation;
        this.speed              =b.speed;
        this.distance           =b.distance;
        this.temperature        =b.temperature;
        this.heartrate          =b.heartrate;
        this.respirationrate    =b.respirationrate;
        this.ehpe               =b.ehpe;
        this.gpsAccuracy        =b.gpsAccuracy;
        this.stamina            =b.stamina;
        this.staminaPotential   =b.staminaPotential;
        this.unknown            =b.unknown;
    }

    /**
     * Update the coordinate
     * @param lat New latitude
     * @param lon New longitude
     */
    public void updateCoordinate(Double lat, Double lon)
    {
        this.latitude=lat;
        this.longitude=lon;
    }
    
    /**
     * Returns a copy of the track point
     * @return New instance of the track point
     */
    public TrackPoint copy()
    {
        TrackPoint point        =new TrackPoint();
        point.dateTime          =dateTime;                // TO DO: make it a clone of dateTime
        point.latitude          =latitude;
        point.longitude         =longitude;
        point.elevation         =elevation;
        point.distance          =distance;
        point.heartrate         =heartrate;
        point.respirationrate   =respirationrate;
        point.speed             =speed;
        point.temperature       =temperature;
        point.ehpe              =ehpe;
        point.gpsAccuracy       =gpsAccuracy;
        point.stamina           =stamina;
        point.staminaPotential  =staminaPotential;
        point.unknown           =unknown;
        return point;
    }
    
    
    @JsonProperty("datetime")
    public ZonedDateTime getDateTime()
    {
        return dateTime;
    }

  
    @JsonProperty("lat")
    public Double getLatitude()
    {
        return latitude;
    }

    @JsonProperty("lon")
    public Double getLongitude()
    {
        return longitude;
    }

    @JsonProperty("ele")
    public Double getElevation()
    {
        return this.elevation;
    }

    @JsonProperty("temp")
    public Integer getTemperature()
    {
        return this.temperature;
    }

    @JsonProperty("speed")
    public Double getSpeed()
    {
        return speed;
    }
    
    @JsonIgnore
    public double getSpeedNotNull()
    {
        double speedValue;
        if (speed==null)
        {
            speedValue=0.0;
        }
        else
        {
            speedValue=speed.doubleValue();
        }
        return speedValue;
    }

    @JsonProperty("dist")
    public Double getDistance()
    {
        return distance;
    }

    @JsonProperty("hr")
    public Integer getHeartrate()
    {
        return heartrate;
    }
    
    @JsonProperty("resp")
    public Double getRespirationrate()
    {
        return respirationrate;
    }

    @JsonIgnore
    public int getHeartrateNotNull()
    {
        int rate;
        if (heartrate==null)
        {
            rate=0;
        }
        else
        {
            rate=heartrate.intValue();
        }
        return rate;
    }

    @JsonIgnore
    public Integer getGpsAccuracy()
    {
        return gpsAccuracy;
    }
    
    @JsonProperty("ehpe")
    public Integer getEhpe()
    {
        return ehpe;
    }
    
    @JsonProperty("stamina")
    public Integer getStamina()
    {
        return stamina;
    }
    
    @JsonProperty("staminaP")
    public Integer getStaminaPotential()
    {
        return staminaPotential;
    }
    
    @JsonIgnore
    public Integer getUnknown()
    {
        return unknown;
    }
    
    /**
     * It has been encountered that the FIT file contains records with 
     * latitude and longitude equal to 0.0 or 180, 180
     * @return True if the point appears valid, false if it is an erronous point
     */
    @JsonIgnore
    public boolean isValid()
    {
        return (Math.round(latitude)!=180 && Math.round(longitude)!=180 && 
                latitude!=0.0 && longitude!=0.0);
    }
    
    @Override
    public int compareTo(TrackPoint other)
    {
        return dateTime.compareTo(other.dateTime);
    }     
    
    /**
     * This method changes the timezone of the timestamp of the point
     * @param timeZone New timezone
     */
    public void setTimeZone(ZoneId timeZone)
    {
        dateTime=dateTime.withZoneSameInstant(timeZone);
    }
}
