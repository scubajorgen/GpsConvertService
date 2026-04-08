/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package net.studioblueplanet.gpsconvertservice;


import net.studioblueplanet.gpsconvertservice.controller.GpsConverterController;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 *
 * @author jorgen
 */
@SpringBootTest
class GpsConvertServiceTest
{
    @Autowired
    private GpsConverterController controller;    
    /**
     * Test of main method, of class GpsConvertService.
     */
    @Test
    void contextLoads() throws Exception    
    {
        assertThat(controller).isNotNull();
    }
    
}
