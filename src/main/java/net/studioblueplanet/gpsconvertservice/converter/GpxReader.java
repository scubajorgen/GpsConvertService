/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package net.studioblueplanet.gpsconvertservice.converter;

import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import net.studioblueplanet.gpsconvertservice.data.Location;
import net.studioblueplanet.gpsconvertservice.data.Track;
import net.studioblueplanet.gpsconvertservice.data.TrackPoint;
import net.studioblueplanet.gpsconvertservice.data.TrackPoint.TrackPointBuilder;
import net.studioblueplanet.gpsconvertservice.data.TrackSegment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

/**
 * GPX reader; reads tracks and waypoints from GPX file
 * @author Jorgen
 */
public class GpxReader
{
    private static final Logger         LOGGER = LogManager.getLogger(GpxReader.class);

    private static GpxReader            theInstance=null;

    /**
     * Private constructor
     */
    private GpxReader()
    {
    }

    /**
     * This method returns the one and only instance of this singleton class
     * @return The instance
     */
    public static GpxReader getInstance()
    {
        if (theInstance==null)
        {
            theInstance=new GpxReader();
        }
        return theInstance;
    }

    /**
     * This method returns an element
     * @param parent Parent from which the element is obtained
     * @param elementName Name of the element
     * @return The element or null if not found
     */
    private Element getChildElement(Element parent, String elementName)
    {
        Element element     =null;
        NodeList nodeList   =parent.getElementsByTagName(elementName);

        if (nodeList.getLength()==1)
        {
            if (nodeList.item(0).getNodeType()==Node.ELEMENT_NODE)
            {
                element     =(Element)nodeList.item(0);
            }
        }
        else
        {
            // We expect 0 or 1 elements in th list
            if (nodeList.getLength()>1)
            {
                LOGGER.error("Number of nodes <{}> tags in GPX file not equal to one as expected...", elementName);
            }
        }
        return element;
    }

    /**
     * This method returns the value of a child element
     * @param parent The parent element
     * @param tagName The name of the child element
     * @return The value of the child element
     */
    private String getChildElementValue(Element parent, String tagName)
    {
        String   value;
        Element element=this.getChildElement(parent, tagName);
        if (element!=null)
        {
            NodeList list=element.getChildNodes();
            Node node=list.item(0);
            if (node!=null)
            {
                value=node.getNodeValue();
            }
            else
            {
                value="";
            }
        }
        else
        {
            value="";
            LOGGER.error("Tag <"+tagName+"> not found in GPX file");
        }
        return value;
    }

    
    /**
     * Parse XML Track element and add the track segments and points to the Track 
     * @param track
     * @param trackElement 
     */
    private void parseTrack(Track track, Element trackElement)
    {
        // If succeeded, get the segments from the track
        NodeList segmentList = trackElement.getElementsByTagName("trkseg");
        if ((segmentList!=null) && (segmentList.getLength()>0))
        {
            // Parse trkseg segments
            for (int j=0; j<segmentList.getLength(); j++)
            {
                // If succeeded, get the points from the route
                NodeList nList = segmentList.item(j).getChildNodes();

                if ((nList!=null) && (nList.getLength()>0))
                {
                    TrackSegment segment=track.appendTrackSegment();
                    for (int i=0; i<nList.getLength(); i++)
                    {
                       Node nNode = nList.item(i);
                       if ((nNode.getNodeType() == Node.ELEMENT_NODE) &&
                           ("trkpt".equals(nNode.getNodeName())))    
                       {
                          Element eElement = (Element) nNode;
                          double longitude =Double.parseDouble(eElement.getAttribute("lon"));
                          double latitude  =Double.parseDouble(eElement.getAttribute("lat"));
                          TrackPoint point=new TrackPointBuilder(latitude, longitude).build();
                          segment.addTrackPoint(point);
                       }
                    }
                }
                else
                {
                    LOGGER.error("No <trkpt> data in {}th <trkseg> in GPX file", (j+1));
                }        
            }
        }
        else
        {
            LOGGER.error("No <rte> data in GPX file");
        }        
        
    }
    
    private void parseRoute(Track track, Element routeElement)
    {
        // If succeeded, get the points from the route
        NodeList nList              = routeElement.getElementsByTagName("rtept");
        
        if ((nList!=null) && (nList.getLength()>0))
        {
            TrackSegment segment=track.appendTrackSegment();
            for (int i=0; i<nList.getLength(); i++)
            {
               Node nNode = nList.item(i);
               if (nNode.getNodeType() == Node.ELEMENT_NODE)
               {
                  Element eElement  = (Element) nNode;

                  double longitude  =Double.parseDouble(eElement.getAttribute("lon"));
                  double latitude   =Double.parseDouble(eElement.getAttribute("lat"));


                  TrackPoint point=new TrackPointBuilder(latitude, longitude).build();
                  segment.addTrackPoint(point);
               }
            }
        }
        else
        {
            LOGGER.error("No <rte> data in GPX file");
        }        
    }
    
    
    private List<Location> parseWaypoints(NodeList waypoints)
    {
        String          name            ="";
        String          description     ="";
        String          symbol          ="";
        double          elevation       =0.0;
        ZonedDateTime   time            =null;

        List<Location> points           =new ArrayList<>();
        for (int i=0; i<waypoints.getLength(); i++)
        {
            Element waypoint            =(Element)waypoints.item(i);
            Element element             =getChildElement(waypoint, "name");
            if (element!=null)
            {
                name                    =element.getTextContent();
            }
            element=getChildElement(waypoint, "desc");
            if (element!=null)
            {
                description             =element.getTextContent();
            }
            element=getChildElement(waypoint, "sym");
            if (element!=null)
            {
                symbol                  =element.getTextContent();
            }
            element=getChildElement(waypoint, "ele");
            if (element!=null)
            {
                elevation=Double.parseDouble(element.getTextContent());
            }
            element=getChildElement(waypoint, "time");
            if (element!=null)
            {
                time=ZonedDateTime.parse(element.getTextContent(), DateTimeFormatter.ISO_DATE_TIME);
            }
            double lat                  =Double.parseDouble(waypoint.getAttribute("lat"));
            double lon                  =Double.parseDouble(waypoint.getAttribute("lon"));
            Location point=new Location(name, description, null, time, lat, lon, elevation, symbol);
            points.add(point);
        }
        return points;
    }

    public List<Location> readWaypointsFromData(byte[] gpxData)
    {
        List<Location>          waypoints=null;

        try
        {
            DocumentBuilderFactory dbFactory    = DocumentBuilderFactory.newInstance();
            dbFactory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            DocumentBuilder dBuilder            = dbFactory.newDocumentBuilder();
            Document doc                        = dBuilder.parse(new java.io.ByteArrayInputStream(gpxData));
            doc.getDocumentElement().normalize();

            Element gpxElement=doc.getDocumentElement();
            if (gpxElement.getNodeName().equals("gpx"))
            {
                NodeList nodes=gpxElement.getElementsByTagName("wpt");
                if (nodes!=null)
                {
                    waypoints=parseWaypoints(nodes);
                }
                else
                {
                    LOGGER.warn("No <wpt> in GPX file");
                }
                
            }
            else
            {
                LOGGER.error("Data does not seem to be a GPX file");
            }
        }
        catch (Exception e)
        {
            LOGGER.error("Error parsing gpx file: {}", e.getMessage());
        }
        return waypoints;
    }
    
    /**
     * This method reads a route consisting of waypoints from file
     * @param gpxData GPX data, e.g. from GPX file
     * @return The route read or null if an error occurred
     */
    public Track readRouteFromData(byte[] gpxData)
    {
        Element                 gpxElement;
        Element                 element;
        Track                   route;

        route=new Track("Software", "filename", 0.0, 0);
        try
        {
            DocumentBuilderFactory dbFactory    = DocumentBuilderFactory.newInstance();
            dbFactory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            DocumentBuilder dBuilder            = dbFactory.newDocumentBuilder();
            Document doc                        = dBuilder.parse(new java.io.ByteArrayInputStream(gpxData));
            doc.getDocumentElement().normalize();

            gpxElement=doc.getDocumentElement();
            if (gpxElement.getNodeName().equals("gpx"))
            {
                // First try to to load points from a <rte>
                element=this.getChildElement(gpxElement, "rte");
                
                if (element!=null)
                {
                    this.parseRoute(route, element);
                }
                else
                {
                    element=this.getChildElement(gpxElement, "trk");
                    if (element!=null)
                    {
                        this.parseTrack(route, element);
                    }
                    else
                    {
                        LOGGER.warn("No <trk> or <rte> in GPX file");
                    }
                }
                NodeList nodes=gpxElement.getElementsByTagName("wpt");
                if (nodes!=null)
                {
                    route.setWaypoints(parseWaypoints(nodes));
                }
                else
                {
                    LOGGER.warn("No <wpt> in GPX file");
                }
                
            }
            else
            {
                route=null;
                LOGGER.error("Data does not seem to be a GPX file");
            }
        }
        catch (Exception e)
        {
            route=null;
            LOGGER.error("Error parsing gpx file: {}", e.getMessage());
        }
        return route;
    } 
}
