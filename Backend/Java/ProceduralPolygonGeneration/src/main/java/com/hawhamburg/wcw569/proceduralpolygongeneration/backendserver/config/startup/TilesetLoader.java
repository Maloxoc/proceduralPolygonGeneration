package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.config.startup;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.common.datatype.TilesetDTO;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.dataaccess.entity.Symmetry;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.dataaccess.entity.TileEntity;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.dataaccess.entity.Tileset;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.logic.api.TileService;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.logic.api.TilesetService;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.logic.wfc.helpers.Helper;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;
import org.w3c.dom.Element;
import org.xml.sax.SAXException;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Loads Tilesets on startup
 */
@Slf4j
@Component
public class TilesetLoader extends WFCResourceLoader {
    private final TilesetService tilesetService;
    private final TileService tileService;

    @Value("${tilesets.path}")
    private String tilesetsPath;

    @Value("${verbose.loading.tilesets}")
    private boolean verboseLoadingTilesets;

    public TilesetLoader(TilesetService tilesetService, TileService tileService) {
        this.tilesetService = tilesetService;
        this.tileService = tileService;
    }

    /**
     * Loads Tilesets from directories specified in application.properties
     * @param args incoming main method arguments
     * @throws IOException if an error occurred while loading a Tileset
     */
    @Override
    public void run(String @NonNull ... args) throws IOException {
        loadFrom(this.tilesetsPath);
    }

    /**
     * Loads all Tilesets in the specified location
     * @param location the location to scan for Tilesets
     * @throws IOException if an error occurred while loading a Tileset
     */
    protected void loadFrom(String location) throws IOException {
        if (this.verboseLoadingTilesets) log.info("loading tilesets from: {}", location);

        String root = basePath + "/" + location;
        String basePattern = "classpath*:" + root;
        Resource[] resources = resolver.getResources(basePattern + "/*.xml");
        for (Resource resource : resources) {
            String fileName = resource.getFilename();
            if (this.verboseLoadingTilesets) log.info("loading tileset: {}", fileName);
            Map<String, List<String>> neighbours = new HashMap<>();

            assert fileName != null;
            String name = fileName.substring(0, fileName.lastIndexOf('.'));

            TilesetDTO tileset = new TilesetDTO();
            tileset.setTilesetName(name);

            File xmlFile = resource.getFile();
            List<String> tileNames = new ArrayList<>();
            try {
                Element rootElement = Helper.getRoot(xmlFile);
                boolean isUnique = Helper.get(rootElement, "unique", false);
                tileset.setUnique(isUnique);

                Element tiles = Helper.elements(rootElement, "tiles").getFirst();

                for (Element tile : Helper.elements(tiles, "tile")) {
                    TileEntity tileEntity = new TileEntity();
                    tileEntity.setParentName(name);

                    tileEntity.setUniqueField(tileset.isUnique());
                    tileEntity.setTileName(Helper.get(tile, "name", ""));
                    tileEntity.setWeight(Helper.get(tile, "weight", 1.0));
                    tileEntity.setSymmetry(Helper.get(tile, "symmetry", Symmetry.NONE));

                    this.tileService.createTileEntity(tileEntity);
                    tileNames.add(tileEntity.getTileName());
                }

                Element Neighbours = Helper.elements(rootElement, "neighbors").getFirst();
                List<Element> neighbourList = Helper.elements(Neighbours, "neighbor");
                for (Element neighbour : neighbourList) {
                    String l = neighbour.getAttribute("left");
                    if (!neighbours.containsKey(l)) {
                        neighbours.put(l, new ArrayList<>());
                    }
                    neighbours.get(l).add(neighbour.getAttribute("right"));
                }
            } catch (SAXException | IOException e) {
                log.error("Error parsing tilesets from: {}", resource.getFilename(), e);
                continue;
            }

            Tileset tilesetEntity = new Tileset();
            tilesetEntity.setName(tileset.getTilesetName());
            tilesetEntity.setUniqueField(tileset.isUnique());
            this.tilesetService.storeTileset(tilesetEntity, tileNames, neighbours);
        }
    }
}
