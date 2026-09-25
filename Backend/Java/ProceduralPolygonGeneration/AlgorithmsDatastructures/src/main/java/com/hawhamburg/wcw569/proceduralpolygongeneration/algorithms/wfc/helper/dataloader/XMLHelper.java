// Copyright (C) 2016 Maxim Gumin, The MIT License (MIT)

package com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.wfc.helper.dataloader;

import com.hawhamburg.wcw569.proceduralpolygongeneration.general.helper.conversion.TypeConverter;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Helper class ported from <a href="https://github.com/mxgmn/WaveFunctionCollapse/blob/master/Helper.cs">Helper.cs</a>
 * Utility class providing helper methods for common operations.
 */
public final class XMLHelper {
    private final static DocumentBuilder builder;

    static {
        try {
            builder = DocumentBuilderFactory.newInstance().newDocumentBuilder();
        } catch (ParserConfigurationException e) {
            throw new RuntimeException(e);
        }
    }

    private XMLHelper() {     //no instantiation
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
        Document document = XMLHelper.builder.parse(xmlFile);
        document.getDocumentElement().normalize();
        return document.getDocumentElement();
    }
}
