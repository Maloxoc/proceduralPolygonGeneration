package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.config.startup;

import com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.wfc.helper.dataloader.TilesetLoader;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.paths.logic.api.PathService;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.dataaccess.entity.TileEntity;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.dataaccess.entity.Tileset;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.logic.api.TileService;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.logic.api.TilesetService;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.config.helper.Relativizer;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastore.Tile;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.helper.collections.Tuple;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;
import org.xml.sax.SAXException;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Loads Tilesets on startup
 */
@Slf4j
@Component
public class TilesetLoaderComponent extends WFCResourceLoader {
    private final TilesetService tilesetService;
    private final TileService tileService;
    private final PathService pathService;

    @Value("${load.tilesets.preset}")
    private String[] tilesetsPaths;

    @Value("${verbose.loading.tilesets}")
    private boolean verboseLoadingTilesets;

    public TilesetLoaderComponent(TilesetService tilesetService, TileService tileService, PathService pathService) {
        this.tilesetService = tilesetService;
        this.tileService = tileService;
        this.pathService = pathService;
    }

    /**
     * Loads Tilesets from directories specified in application.properties
     */
    @Override
    public void afterSingletonsInstantiated() {
        log.info("Loading tilesets");
        for (String tilesetPath : tilesetsPaths) {
            loadFrom(tilesetPath);
        }
    }

    /**
     * Loads all Tilesets in the specified location
     * @param location the location to scan for Tilesets
     */
    protected void loadFrom(String location) {
        if (this.verboseLoadingTilesets) log.info("loading tilesets from: {}", location);

        String basePattern = this.basePath + "/" + location;
        String pattern = "classpath*:" + basePattern;
        Resource[] resources;
        try {
            resources = resolver.getResources(pattern + "/*.xml");
        } catch (IOException e) {
            log.error("Cannot load tilesets from: {}", location, e);
            throw new RuntimeException(e);
        }

        for (Resource resource : resources) {
            try{
                String fileName = resource.getFilename();
                if (this.verboseLoadingTilesets) log.info("loading tileset: {}", fileName);
                Map<String, Set<String>> neighbours;
                List<String> tileNames = new ArrayList<>();

                assert fileName != null;
                String name = fileName.substring(0, fileName.lastIndexOf('.'));

                Tileset tilesetEntity = new Tileset();
                tilesetEntity.setName(name);

                boolean isUnique = false;

                Path absolutePath = this.pathService.resolveUnpackedPath(Relativizer.relativePath(resource, this.basePath));
                Tuple<List<Tile>, Map<String, Set<String>>> tileSetTuple = TilesetLoader.loadTiles(absolutePath);
                for (Tile tile : tileSetTuple.getFirst()){
                    TileEntity entity = new TileEntity();
                    entity.setParentName(tile.getParentName());
                    entity.setSymmetry(tile.getSymmetry());
                    entity.setTileName(tile.getTileName());
                    entity.setUniqueField(tile.isUniqueField());
                    entity.setWeight(tile.getWeight());
                    this.tileService.createTileEntity(entity);

                    isUnique = entity.isUniqueField();
                    tileNames.add(entity.getTileName());
                }

                neighbours = tileSetTuple.getSecond();
                tilesetEntity.setUniqueField(isUnique);
                this.tilesetService.storeTileset(tilesetEntity, tileNames, neighbours);
            } catch (SAXException | IOException e) {
                log.error("Error parsing tilesets from: {}", resource.getFilename(), e);
            }
        }
    }
}
