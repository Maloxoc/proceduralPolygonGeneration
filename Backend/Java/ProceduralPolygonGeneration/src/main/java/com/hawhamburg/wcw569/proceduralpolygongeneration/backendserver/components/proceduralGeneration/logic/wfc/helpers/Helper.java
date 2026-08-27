// Copyright (C) 2016 Maxim Gumin, The MIT License (MIT)

package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.logic.wfc.helpers;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.common.TypeConverter;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * Helper class ported from <a href="https://github.com/mxgmn/WaveFunctionCollapse/blob/master/Helper.cs">Helper.cs</a>
 * Utility class providing helper methods for common operations.
 */
public final class Helper {
    private final static DocumentBuilder builder;

    static {
        try {
            builder = DocumentBuilderFactory.newInstance().newDocumentBuilder();
        } catch (ParserConfigurationException e) {
            throw new RuntimeException(e);
        }
    }

    private Helper() {     //no instantiation
    }

    /**
     * Selects a random index based on the provided weights and a random value
     * @param weights Array of weights for each index.
     * @param r Random value between [0, 1].
     * @return The selected index based on the weights.
     */
    public static int random(double[] weights, double r){
        double sum = Arrays.stream(weights).sum();
        double threshold = r * sum;

        double partialSum = 0;
        for (int i = 0; i < weights.length; i++) {
            partialSum += weights[i];
            if (partialSum > threshold) return i;
        }

        return 0;
    }

    /**
     * Retrieves the value of an attribute from an XML element and converts it to the specified type.
     *
     * @param element XML element to search for the attribute.
     * @param attribute Name of the attribute.
     * @param defaultValue Default Value to return if the attribute is not found.
     * @return Converted value of the attribute, or defaultValue if not found.
     * @param <T> Type to convert the attribute value to.
     */
    public static <T> T get(Element element, String attribute, T defaultValue){
        if (!element.hasAttribute(attribute)) return defaultValue;

        String value = element.getAttribute(attribute);
        return TypeConverter.convert(value, defaultValue);
    }

    /**
     * Filters child elements of an XML element by their names.
     * @param element XML element to filter child elements from.
     * @param names Names of the child elements to include.
     * @return List of child elements with matching names.
     */
    public static List<Element> elements(Element element, String... names){
        List<Element> result = new ArrayList<>();
        NodeList nodes = element.getChildNodes();

        for (int i = 0; i < nodes.getLength(); i++) {
            if (nodes.item(i) instanceof Element child){
                for (String name : names){
                    if (child.getTagName().equals(name)){
                        result.add(child);
                        break;
                    }
                }
            }
        }
        return result;
    }

    /**
     * Parses an XML file and returns the root element
     * @param xmlFile the file to parse
     * @return the root node of the file
     * @throws IOException if the File can not be read
     * @throws SAXException if the file is malformed
     */
    public static Element getRoot(File xmlFile) throws IOException, SAXException {
        Document document = Helper.builder.parse(xmlFile);
        document.getDocumentElement().normalize();
        return document.getDocumentElement();
    }



    /**
     * Fills a Map mapping Longs to RGB-Values
     * @param colourMap the map to fill
     */
    public static void fillColourMap(Map<Long, Integer> colourMap){
        int n = colourMap.size();
        Color[] colors = new Color[n];

        float separation = 1.0f / n;
        for (int i = 0; i < n; i++){
            float h = separation * i;
            colors[i] = Color.getHSBColor(h, 1, 1);
        }

        int counter = 0;
        for (Long id : colourMap.keySet()){
            colourMap.put(id, colors[counter++].getRGB());
        }
    }
}
