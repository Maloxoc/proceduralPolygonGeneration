package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.logic.impl;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.dataaccess.entity.SampleEntity;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.dataaccess.repo.SampleRepository;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.logic.api.SampleService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

/**
 * Implementation of SampleService
 */
@Slf4j
@Service
class SampleServiceImpl implements SampleService {
    private final SampleRepository sampleRepository;

    // TODO fix customSamplesName can not be assigned
    @Value("${path.samples.custom}")
    @SuppressWarnings("unused")
    private static String customSamplesName;

    private static final DocumentBuilder builder;
    private static final Transformer transformer;
    private final File customSamplesFile = getOrCreateCustomSamples();
    private static final Path customSamplesPath = Paths.get("src", "main", "resources", "customSamples.xml");

    static {
        try {
            builder = DocumentBuilderFactory.newInstance().newDocumentBuilder();
            transformer = TransformerFactory.newInstance().newTransformer();
        } catch (ParserConfigurationException | TransformerException e) {
            log.error(e.getMessage(), e);
            throw new RuntimeException(e);
        }
    }

    @Autowired
    public SampleServiceImpl(SampleRepository repo) throws TransformerException {
        this.sampleRepository = repo;
    }

    @Override
    public List<SampleEntity> getSamples() {
        return this.sampleRepository.findAll();
    }

    @Override
    public SampleEntity getSample(String sampleName) {
        return this.sampleRepository.findBySampleName(sampleName);
    }

    @Override
    public boolean existsSample(String sampleName) {
        return this.sampleRepository.existsSampleBySampleName(sampleName);
    }

    @Override
    public void addSample(SampleEntity sample) {
        if (existsSample(sample.getSampleName())){
            int count = 0;
            do {
                sample.setSampleName(sample.getSampleName() + count);
            } while (existsSample(sample.getSampleName() +  count++));
        }

        this.sampleRepository.save(sample);
    }

    @Override
    public void storeSample(SampleEntity sample) {
        try {
            Document doc = SampleServiceImpl.builder.parse(customSamplesFile);
            Element root = doc.getDocumentElement();
            Element sampleElement = doc.createElement(sample.getModelType().tagName());
            sampleElement.setAttribute("name", sample.getName());
            sampleElement.setAttribute("sampleName", sample.getSampleName());
            sampleElement.setAttribute("N", String.valueOf(sample.getN()));
            sampleElement.setAttribute("size", String.valueOf(sample.getSize()));
            sampleElement.setAttribute("height", String.valueOf(sample.getHeight()));
            sampleElement.setAttribute("width", String.valueOf(sample.getWidth()));
            sampleElement.setAttribute("limit", String.valueOf(sample.getSampleLimit()));
            sampleElement.setAttribute("heuristic", String.valueOf(sample.getHeuristic()));
            sampleElement.setAttribute("seed",  String.valueOf(sample.getSeed()));
            sampleElement.setAttribute("symmetry", String.valueOf(sample.getSymmetry()));
            sampleElement.setAttribute("ground", String.valueOf(sample.isGround()));
            sampleElement.setAttribute("periodic",  String.valueOf(sample.isPeriodic()));
            sampleElement.setAttribute("periodicInput",  String.valueOf(sample.isPeriodicInput()));
            sampleElement.setAttribute("blackBackground",  String.valueOf(sample.isBlackBackground()));
            sampleElement.setAttribute("deletable",  String.valueOf(sample.isDeletable()));

            root.appendChild(sampleElement);
            StreamResult result = new StreamResult(customSamplesFile);
            DOMSource source = new DOMSource(doc);
            SampleServiceImpl.transformer.transform(source, result);

        } catch (SAXException | IOException  | TransformerException e) {
            log.error(e.getMessage());
        }
    }

    @Override
    public boolean deleteSample(String sampleName) {
        if (!this.sampleRepository.isDeletableBySampleName(sampleName)) return false;

        try {
            Document doc = builder.parse(customSamplesFile);
            Element root = doc.getDocumentElement();

            NodeList children = root.getChildNodes();

            for (int i = 0; i < children.getLength(); i++) {
                Node child = children.item(i);
                if (child.getNodeType() == Node.ELEMENT_NODE) {
                    Element childElement = (Element) child;
                    String sampleNameAttribute = childElement.getAttribute("sampleName");
                    if (sampleName.equals(sampleNameAttribute)) {
                        root.removeChild(child);
                        i--;
                    }
                }
            }


            // Write the changes back to the same file
            DOMSource source = new DOMSource(doc);
            StreamResult result = new StreamResult(this.customSamplesFile);
            SampleServiceImpl.transformer.transform(source, result);

            this.sampleRepository.delete(this.sampleRepository.findBySampleName(sampleName));
        } catch (SAXException | IOException | TransformerException e) {
            log.error(e.getMessage());
            return false;
        }
        return true;
    }

    /**
     * Returns the custom sample file. If it does not exist, it is created
     * @return the custom sample file
     * @throws TransformerException if the file is malformed
     */
    private File getOrCreateCustomSamples() throws TransformerException {
        if (Files.notExists(customSamplesPath)){
            Document doc = builder.newDocument();
            Element root = doc.createElement("samples");
            doc.appendChild(root);
            DOMSource source = new DOMSource(doc);

            File file = new File(customSamplesPath.toUri());

            StreamResult result = new StreamResult(file);
            SampleServiceImpl.transformer.transform(source, result);
            return file;
        }
        return customSamplesPath.toFile();
    }
}
