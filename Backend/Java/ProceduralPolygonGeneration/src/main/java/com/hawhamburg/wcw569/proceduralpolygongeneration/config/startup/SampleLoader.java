package com.hawhamburg.wcw569.proceduralpolygongeneration.config.startup;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.common.datatype.SampleDTO;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.logic.api.SampleService;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.logic.wfc.helpers.Helper;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.logic.wfc.helpers.TypeConverter;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.xml.sax.SAXException;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import java.io.File;
import java.io.IOException;

@Slf4j
@Component
public class SampleLoader extends WFCResourceLoader {

    private final SampleService sampleService;

    @Value("${samples.path}")
    private String samplePath;

    public SampleLoader(SampleService sampleService) {
        this.sampleService = sampleService;
    }

    @Override
    public void run(String @NonNull ... args) throws IOException {
        log.info("loading samples from: {}", this.basePath);
        loadFrom("");
    }

    protected void loadFrom(String location) throws IOException {
        Resource resource = resolver.getResource("classpath:" + samplePath + ".xml");

        try {
            File xmlFile = resource.getFile();
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document document = builder.parse(xmlFile);

            document.getDocumentElement().normalize();

            Element root = document.getDocumentElement();
            for (Element sample : Helper.elements(root, "simpletiled", "overlapping")){
                SampleDTO sampleDTO = new SampleDTO();
                sampleDTO.setName(sample.getAttribute("name"));
                sampleDTO.setSampleName(sample.getAttribute("name"));
                sampleDTO.setN(TypeConverter.convert(sample.getAttribute("N"), 3));
                sampleDTO.setLimit(TypeConverter.convert(sample.getAttribute("limit"), -1));
                sampleDTO.setPeriodic(TypeConverter.convert(sample.getAttribute("periodic"), false));
                sampleDTO.setPeriodicInput(TypeConverter.convert(sample.getAttribute("periodicInput"), false));
                sampleDTO.setGround(TypeConverter.convert(sample.getAttribute("ground"), false));
                sampleDTO.setSize(TypeConverter.convert(sample.getAttribute("size"), 48));
                sampleDTO.setHeight(TypeConverter.convert(sample.getAttribute("height"), sampleDTO.getSize()));
                sampleDTO.setWidth(TypeConverter.convert(sample.getAttribute("width"), sampleDTO.getWidth()));
                sampleDTO.setSeed(TypeConverter.convert(sample.getAttribute("seed"), -1));
                sampleDTO.setBlackBackground(TypeConverter.convert(sample.getAttribute("blackBackground"), false));
                sampleDTO.setSymmetry(TypeConverter.convert(sample.getAttribute("symmetry"), 0));
                sampleDTO.setHeuristic(sample.getAttribute("heuristic"));
                sampleDTO.setModelType(sample.getTagName());

                sampleService.storeSample(sampleDTO);
            }

        } catch (ParserConfigurationException | SAXException e) {
            throw new RuntimeException(e);
        }
    }
}
