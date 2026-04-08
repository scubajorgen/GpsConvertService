/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package net.studioblueplanet.gpsconvertservice.controller;


import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Base64;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.springframework.http.MediaType;


/**
 *
 * @author jorgen
 */
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
class GpsConverterControllerTest
{
    String testBody1="{\"trackType\":\"ozi\", "+
                     "\"trackData\":\"T3ppRXhwbG9yZXIgVHJhY2sgUG9pbnQgRmlsZSBWZXJzaW9uIDIuMQpXR1MgODQKQWx0aXR1ZGUgaXMgaW4"+
                     "gRmVldApSZXNlcnZlZCAzCjAsMiwyNTUsVGVzdCAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAsMCwwLDIsODQyMTM3NiwtMSwwCjMKICAyOC4"+
                     "5MjE1OTYsIC0xMy42NTUwMzAsMSwgLTc3Ny4wLDQ2MTAwLjgwNTkzOTgsIDE5LU1hci0yNiwgMTk6MjA6MzMKICAyOC45MjE1NjgsIC0xMy42NTU5MDk"+
                     "sMCwgLTc3Ny4wLDQ2MTAwLjgwNTk1MjQsIDE5LU1hci0yNiwgMTk6MjA6MzQKICAyOC45MjA5MTAsIC0xMy42NTU5MjAsMCwgLTc3Ny4wLDQ2MTAwLjg"+
                     "wNTk2NzMsIDE5LU1hci0yNiwgMTk6MjA6MzUK\"}";
        
    
    /**
     * Read file and return as BASE64 encoded string
     * @param fileName
     * @return
     * @throws IOException 
     */
    private static String readAsBase64(String fileName) throws IOException
    {
        File file=new File(fileName);
        byte[] data = Files.readAllBytes(file.toPath());
        return Base64.getEncoder().encodeToString(data);
    }
    
    @LocalServerPort
    private int port;

    @Autowired
    private RestTestClient restTestClient;

    /**
     * Test of convertTrack method, of class GpsConverterController.
     */
    @Test
    void testConvertTrack() throws IOException
    {

        System.out.println("convertTrack - Ozi");
        Payload payload;
        payload=new Payload();
        payload.setCompressionMaxError(0.3);
        payload.setSmoothingAccuracy(10.0);
        payload.setCompressionEnabled(false);
        payload.setSmoothingEnabled(false);
        payload.setDeviceReference("Test Device");
        payload.setFileReference("test.ozi");
        payload.setTrackType("ozi");
        payload.setTrackData("T3ppRXhwbG9yZXIgVHJhY2sgUG9pbnQgRmlsZSBWZXJzaW9uIDIuMQpXR1MgODQKQWx0aXR1ZGUgaXMgaW4"+
                             "gRmVldApSZXNlcnZlZCAzCjAsMiwyNTUsVGVzdCAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAsMCwwLDIsODQyMTM3NiwtMSwwCjMKICAyOC4"+
                             "5MjE1OTYsIC0xMy42NTUwMzAsMSwgLTc3Ny4wLDQ2MTAwLjgwNTkzOTgsIDE5LU1hci0yNiwgMTk6MjA6MzMKICAyOC45MjE1NjgsIC0xMy42NTU5MDk"+
                             "sMCwgLTc3Ny4wLDQ2MTAwLjgwNTk1MjQsIDE5LU1hci0yNiwgMTk6MjA6MzQKICAyOC45MjA5MTAsIC0xMy42NTU5MjAsMCwgLTc3Ny4wLDQ2MTAwLjg"+
                             "wNTk2NzMsIDE5LU1hci0yNiwgMTk6MjA6MzUK");
        payload.setWaypointsType(null);
        payload.setWaypointsData("");
        
        File file=new File("src/test/resources/result01.json");
        String expected=new String(Files.readAllBytes(file.toPath()));

        restTestClient.post()
                        .uri("http://localhost:%d/track".formatted(port))
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(payload)
                        .exchange()
                        .expectBody(String.class)
                        .isEqualTo(expected);
    }

    
    /**
     * Test of convertTrack method, of class GpsConverterController.
     */
    @Test
    void testConvertTrack2() throws IOException
    {
        System.out.println("Controller - Fenix 7 track with one waypoint");
        Payload payload;
        payload=new Payload();
        payload.setCompressionMaxError(0.3);
        payload.setSmoothingAccuracy(10.0);
        payload.setCompressionEnabled(false);
        payload.setSmoothingEnabled(false);
        payload.setDeviceReference("Test Device");
        payload.setFileReference("test.fit");
        payload.setTrackType("fit");
        payload.setTrackData(readAsBase64("src/test/resources/2024-09-25-09-32-00-greece.fit"));
        payload.setWaypointsType("fit");
        payload.setWaypointsData(readAsBase64("src/test/resources/Lctns_20240925.fit"));
        
        File file=new File("src/test/resources/result02.json");
        String expected=new String(Files.readAllBytes(file.toPath()));
        
        restTestClient.post()
                        .uri("http://localhost:%d/track".formatted(port))
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(payload)
                        .exchange()
                        .expectBody(String.class)
                        .isEqualTo(expected);
    }

    /**
     * Test of convertTrack method, of class GpsConverterController.
     */
    @Test
    void testConvertTrack3() throws IOException
    {
        System.out.println("Controller - GPSMAP track with two waypoint");
        Payload payload;
        payload=new Payload();
        payload.setCompressionMaxError(0.3);
        payload.setSmoothingAccuracy(10.0);
        payload.setCompressionEnabled(false);
        payload.setSmoothingEnabled(false);
        payload.setDeviceReference("Test Device");
        payload.setFileReference("test.fit");
        payload.setTrackType("fit");
        payload.setTrackData(readAsBase64("src/test/resources/20260326_GPSMAP66_track.fit"));
        payload.setWaypointsType("gpx");
        payload.setWaypointsData(readAsBase64("src/test/resources/20260326_GPSMAP66_waypoints.gpx"));
        
        File file=new File("src/test/resources/result03.json");
        String expected=new String(Files.readAllBytes(file.toPath()));
        
        restTestClient.post()
                        .uri("http://localhost:%d/track".formatted(port))
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(payload)
                        .exchange()
                        .expectBody(String.class)
                        .isEqualTo(expected);
    }
}
