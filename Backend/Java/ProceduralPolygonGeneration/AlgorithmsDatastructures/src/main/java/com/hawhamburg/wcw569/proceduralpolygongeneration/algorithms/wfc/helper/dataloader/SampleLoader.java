package com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.wfc.helper.dataloader;

import com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.wfc.model.Heuristic;
import com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.wfc.model.Model;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastore.Sample;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.helper.conversion.TypeConverter;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.PublicClass;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.PublicMethod;
import org.w3c.dom.Element;
import org.xml.sax.SAXException;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Defines functions for loading Samples from an XML-file
 */
@PublicClass
public class SampleLoader {
    private SampleLoader() {   // No instantiation
    }

    /**
     * Loads all samples from a specified file
     * @param samplePath the path to the file
     * @return a list of all samples in the file
     * @throws IOException if an error occurs while loading the file
     * @throws SAXException if an error occurs while parsing the file
     */
    @PublicMethod
    public static List<Sample> loadSamples(Path samplePath) throws IOException, SAXException {
        List<Sample> samples = new ArrayList<>();

        Element root = XMLHelper.getRoot(samplePath.toFile());
        for (Element elements : XMLHelper.elements(root,
                Model.Available.SIMPLE.tagName(),
                Model.Available.OVERLAPPING.tagName(),
                Model.Available.SIMPLEID.tagName())
        ) {
            samples.add(loadSample(elements));
        }

        return samples;
    }

    /**
     * Parses the Sample defined in a specified Element
     * @param currentElement the XML-tag to parse
     * @return the sample parsed from the tag
     */
    private static Sample loadSample(Element currentElement){
        Sample sample = new Sample();

        sample.setName(XMLHelper.get(currentElement, "name", "name"));
        sample.setSampleName(XMLHelper.get(currentElement, "sampleName", sample.getName()));
        sample.setN(XMLHelper.get(currentElement, "N", 3));
        sample.setSampleLimit(XMLHelper.get(currentElement, "limit", -1));
        sample.setPeriodic(XMLHelper.get(currentElement, "periodic", false));
        sample.setPeriodicInput(XMLHelper.get(currentElement, "periodicInput", true));
        sample.setGround(XMLHelper.get(currentElement, "ground", false));
        sample.setSize(XMLHelper.get(currentElement, "size", 48));
        sample.setHeight(XMLHelper.get(currentElement, "height", sample.getSize()));
        sample.setWidth(XMLHelper.get(currentElement, "width", sample.getSize()));
        sample.setSeed(XMLHelper.get(currentElement, "seed", -1));
        sample.setBlackBackground(XMLHelper.get(currentElement, "blackBackground", false));
        sample.setSymmetry(XMLHelper.get(currentElement, "symmetry", 8));
        sample.setDeletable(XMLHelper.get(currentElement, "deletable", false));
        sample.setHeuristic(XMLHelper.get(currentElement, "heuristic", Heuristic.ENTROPY));
        sample.setModelType(TypeConverter.convert(currentElement.getTagName(), Model.Available.SIMPLE));

        return sample;
    }
}