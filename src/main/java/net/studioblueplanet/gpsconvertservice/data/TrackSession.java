/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package net.studioblueplanet.gpsconvertservice.data;

import java.time.ZonedDateTime;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * This class represents the metadata of the activity logged in the Track.
 * The meta data consists of statistics.
 * @author jorgen
 */
public class TrackSession
{
    private static final Logger             LOGGER                  = LogManager.getLogger(TrackSession.class);

    // Info from session
    private String                          mode;                   // 
    private String                          sport;                  // Sport, like running, cycling
    private String                          subSport;               // Sub sport, like trail running
    private ZonedDateTime                   startTime;              // Session start
    private ZonedDateTime                   endTime;                // Session end
    private Long                            elapsedTime;            // Total elapsed time between end and start in s
    private Long                            timedTime;              // Net elapsed time (ecluding pauses) in s
    private Double                          startLat;               // degrees
    private Double                          startLon;               // degrees
    private Double                          distance;               // m
    private Double                          averageSpeed;           // km/h
    private Double                          maxSpeed;               // km/h
    private Integer                         ascent;                 // m
    private Integer                         descent;                // m
    private Double                          calories;               // cal
    private Double                          grit;                   // Garmin Grit in kGrit
    private Double                          flow;                   // Garmin FLOW
    private Integer                         jumpCount;              // Garmin Jumps    
    
    private Integer                         avgHeartRate;           // bpm
    private Integer                         maxHeartRate;          
    private Double                          avgRespirationRate;     // breaths per minute
    private Double                          minRespirationRate;
    private Double                          maxRespirationRate;
    private Integer                         avgCadence;             // rpm or strids/min
    private Integer                         maxCadence;
    private Integer                         avgPower;               // Watt
    private Integer                         maxPower;
    private Integer                         avgTemperature;         // deg C
    private Integer                         minTemperature;
    private Integer                         maxTemperature;
    private Double                          avgStrokeDistance;
    private Integer                         totalCycles;
    private Double                          totalAerobicTrainingEffect;
    private Double                          totalAnaerobicTrainingEffect;
    private Double                          exerciseLoad;
 
    public String getMode()
    {
        return mode;
    }

    public void setMode(String mode)
    {
        this.mode = mode;
    }

    public String getSport()
    {
        return sport;
    }

    public void setSport(String sport)
    {
        this.sport = sport;
    }

    public String getSubSport()
    {
        return subSport;
    }

    public void setSubSport(String subSport)
    {
        this.subSport = subSport;
    }

    public ZonedDateTime getStartTime()
    {
        return startTime;
    }

    public void setStartTime(ZonedDateTime startTime)
    {
        this.startTime = startTime;
    }

    public ZonedDateTime getEndTime()
    {
        return endTime;
    }

    public void setEndTime(ZonedDateTime endTime)
    {
        this.endTime = endTime;
    }

    public Long getElapsedTime()
    {
        return elapsedTime;
    }

    public void setElapsedTime(Long elapsedTime)
    {
        this.elapsedTime = elapsedTime;
    }

    public Long getTimedTime()
    {
        return timedTime;
    }

    public void setTimedTime(Long timedTime)
    {
        this.timedTime = timedTime;
    }

    public Double getStartLat()
    {
        return startLat;
    }

    public void setStartLat(Double startLat)
    {
        this.startLat = startLat;
    }

    public Double getStartLon()
    {
        return startLon;
    }

    public void setStartLon(Double startLon)
    {
        this.startLon = startLon;
    }

    public Double getDistance()
    {
        return distance;
    }

    public void setDistance(Double distance)
    {
        this.distance = distance;
    }

    public Double getAverageSpeed()
    {
        return averageSpeed;
    }

    public void setAverageSpeed(Double averageSpeed)
    {
        this.averageSpeed = averageSpeed;
    }

    public Double getMaxSpeed()
    {
        return maxSpeed;
    }

    public void setMaxSpeed(Double maxSpeed)
    {
        this.maxSpeed = maxSpeed;
    }

    public Integer getAscent()
    {
        return ascent;
    }

    public void setAscent(Integer ascent)
    {
        this.ascent = ascent;
    }

    public Integer getDescent()
    {
        return descent;
    }

    public void setDescent(Integer descent)
    {
        this.descent = descent;
    }

    public Double getGrit()
    {
        return grit;
    }

    public void setGrit(Double grit)
    {
        this.grit = grit;
    }

    public Double getFlow()
    {
        return flow;
    }

    public void setFlow(Double flow)
    {
        this.flow = flow;
    }

    public Double getCalories()
    {
        return calories;
    }

    public void setCalories(Double calories)
    {
        this.calories = calories;
    }

    public Integer getJumpCount()
    {
        return jumpCount;
    }

    public void setJumpCount(Integer jumpCount)
    {
        this.jumpCount = jumpCount;
    }

    public Integer getAvgHeartRate()
    {
        return avgHeartRate;
    }

    public void setAvgHeartRate(Integer avgHeartRate)
    {
        this.avgHeartRate = avgHeartRate;
    }

    public Integer getMaxHeartRate()
    {
        return maxHeartRate;
    }

    public void setMaxHeartRate(Integer maxHeartRate)
    {
        this.maxHeartRate = maxHeartRate;
    }

    public Double getAvgRespirationRate()
    {
        return avgRespirationRate;
    }

    public void setAvgRespirationRate(Double avgRespirationRate)
    {
        this.avgRespirationRate = avgRespirationRate;
    }

    public Double getMinRespirationRate()
    {
        return minRespirationRate;
    }

    public void setMinRespirationRate(Double minRespirationRate)
    {
        this.minRespirationRate = minRespirationRate;
    }

    public Double getMaxRespirationRate()
    {
        return maxRespirationRate;
    }

    public void setMaxRespirationRate(Double maxRespirationRate)
    {
        this.maxRespirationRate = maxRespirationRate;
    }

    public Integer getAvgCadence()
    {
        return avgCadence;
    }

    public void setAvgCadence(Integer avgCadence)
    {
        this.avgCadence = avgCadence;
    }

    public Integer getMaxCadence()
    {
        return maxCadence;
    }

    public void setMaxCadence(Integer maxCadence)
    {
        this.maxCadence = maxCadence;
    }

    public Integer getAvgPower()
    {
        return avgPower;
    }

    public void setAvgPower(Integer avgPower)
    {
        this.avgPower = avgPower;
    }

    public Integer getMaxPower()
    {
        return maxPower;
    }

    public void setMaxPower(Integer maxPower)
    {
        this.maxPower = maxPower;
    }

    public Integer getAvgTemperature()
    {
        return avgTemperature;
    }

    public void setAvgTemperature(Integer avgTemperature)
    {
        this.avgTemperature = avgTemperature;
    }

    public Integer getMinTemperature()
    {
        return minTemperature;
    }

    public void setMinTemperature(Integer minTemperature)
    {
        this.minTemperature = minTemperature;
    }

    public Integer getMaxTemperature()
    {
        return maxTemperature;
    }

    public void setMaxTemperature(Integer maxTemperature)
    {
        this.maxTemperature = maxTemperature;
    }

    public Double getAvgStrokeDistance()
    {
        return avgStrokeDistance;
    }

    public void setAvgStrokeDistance(Double avgStrokeDistance)
    {
        this.avgStrokeDistance = avgStrokeDistance;
    }

    public Integer getTotalCycles()
    {
        return totalCycles;
    }

    public void setTotalCycles(Integer totalCycles)
    {
        this.totalCycles = totalCycles;
    }

    public Double getTotalAerobicTrainingEffect()
    {
        return totalAerobicTrainingEffect;
    }

    public void setTotalAerobicTrainingEffect(Double totalAerobicTrainingEffect)
    {
        this.totalAerobicTrainingEffect = totalAerobicTrainingEffect;
    }

    public Double getTotalAnaerobicTrainingEffect()
    {
        return totalAnaerobicTrainingEffect;
    }

    public void setTotalAnaerobicTrainingEffect(Double totalAnaerobicTrainingEffect)
    {
        this.totalAnaerobicTrainingEffect = totalAnaerobicTrainingEffect;
    }

    public Double getExerciseLoad()
    {
        return exerciseLoad;
    }

    public void setExerciseLoad(Double exerciseLoad)
    {
        this.exerciseLoad = exerciseLoad;
    }
    
    public void sessionInfo(int messageIndex)
    {
        if (startTime!=null && endTime!=null)
        {
            LOGGER.info("SESSION        : {}", messageIndex);
            LOGGER.info("Time           : {}-{}", startTime.toString(), endTime.toString());
            LOGGER.info("Duration       : {}/{} sec", elapsedTime, timedTime);
            LOGGER.info("Distance       : {} km", distance);
            LOGGER.info("Speed          : average {}, max {} km/h", averageSpeed, maxSpeed);
            LOGGER.info("Ascent/Descent : {}/{} m", ascent, descent);
            LOGGER.info("Sport          : {} - {}", sport, subSport);
            LOGGER.info("Mode           : {}", mode);
            LOGGER.info("Temperature    : min {} avg {} max {} C", minTemperature, avgTemperature, maxTemperature);
            LOGGER.info("Heart rate     : avg {} max {} bpm", avgHeartRate, maxHeartRate);
            LOGGER.info("Resp. rate     : min {} avg {} max {} pm", minRespirationRate, avgRespirationRate, maxRespirationRate);
            LOGGER.info("Power          : avg {} max {} Watt", avgPower, maxPower);
            LOGGER.info("Cadence        : avg {} max {} rpm", avgCadence, maxCadence);
            LOGGER.info("Avg Stroke dist: {} m", avgStrokeDistance);
            LOGGER.info("Total Cycles   : {}", totalCycles);
            LOGGER.info("TrainingEffect : aerobic {} anaerobic {}", totalAerobicTrainingEffect, totalAnaerobicTrainingEffect);
            LOGGER.info("Exercise Load  : {}", exerciseLoad);

            if ("OFF ROAD".equals(mode))
            {
                LOGGER.info("Grit           : {} kGrit", grit);
                LOGGER.info("Flow           : {}", flow);
                LOGGER.info("Jumps          : {}", jumpCount);
            }
            LOGGER.info("Calories       : {} cal", calories);
        }
        else
        {
            LOGGER.error("Session does not contain start and end time");
        }
    }
}
