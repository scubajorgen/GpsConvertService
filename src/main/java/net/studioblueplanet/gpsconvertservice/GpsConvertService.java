/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package net.studioblueplanet.gpsconvertservice;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * The main class
 * @author jorgen
 */
@SpringBootApplication
public class GpsConvertService
{
    private static final Logger LOGGER = LoggerFactory.getLogger(GpsConvertService.class);
    
    /**
     * The main function
     * @param args Startup arguments, not used
     */
    public static void main(String[] args) 
    {
        LOGGER.info("Starting GPS Convert Services");
        SpringApplication.run(GpsConvertService.class, args);
    }
}
