// Copyright (C) 2016 Maxim Gumin, The MIT License (MIT)

package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.logic.wfc;

import com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.wfc.model.*;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.dataaccess.entity.NeighbourEntity;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.dataaccess.entity.SampleEntity;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.dataaccess.entity.Tileset;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.logic.api.TilesetService;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastore.TileInformation;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.tiles.id.IdTile;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.tiles.id.IdTileExtractor;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.tiles.id.IdTileManager;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.datamap.idmap.IdMapIO;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.helper.conversion.NumberMapConverter;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StopWatch;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;

/**
 * The entry point of an WFC generation. Determines what model to use and handles the outputs of WFC Models.
 * Loosely related to the original WFC implementation: <a href="https://github.com/mxgmn/WaveFunctionCollapse/blob/master/Program.cs">Program.cs</a>
 */
@Slf4j
@Component
public class EntryPoint {

    @Value("${default.out.path}")
    private String defaultOutPath;

    @Value("${path.tilesets}")
    private String tilesetPath;

    @Value("${path.samples.images}")
    private String samplePath;

    //TODO: src/main/resources/ automatisch erfassen lassen
    private final static Path resourceDir = Paths.get("src/main/resources/");

    private int generationCounter = 0;
    private final TilesetService tilesetService;

    @Autowired
    public EntryPoint(TilesetService tilesetService) {
        this.tilesetService = tilesetService;
    }

    @PostConstruct
    private void setUpDirectories(){
        File directory = createIfNotExists();


        log.info("Deleting previous outputs");
        for (File file : Objects.requireNonNull(directory.listFiles())){
            log.info("deleting file: {}", file.getAbsolutePath());
            boolean deleted = file.delete();
            if (!deleted) log.info("failed to delete file: {}", file.getAbsolutePath());
        }
    }

    /**
     * Runs WFC for a specified Sample. Emphasizes Image generation
     * @param sample the sample to process
     * @return the name of the generated files
     * @throws IOException if an error occurred while saving the image
     */
    public String run(SampleEntity sample) throws IOException {
        return runModel(getModel(sample), sample);
    }

    /**
     * Runs WFC for a specified Sample. Emphasizes custom datastructures
     * @param sample the sample to process
     * @param ids the ID-Map to generate for
     * @return the name of the generated files
     * @throws IOException if an error occurred while saving the image
     */
    public String runIdModel(SampleEntity sample, List<List<Integer>> ids) throws IOException {
        return runModel(createSimpleIdModel(sample, ids, false), sample);
    }

    /**
     * Runs WFC for a specified Sample
     * @param model the model to run
     * @param sample the sample to run
     * @return the name of the generated files
     */
    private String runModel(Model model, SampleEntity sample) {
        int task = this.generationCounter++;
        log.info("Starting procedural generation with WFC (Task {})",  task);

        StopWatch stopWatch = new StopWatch();
        stopWatch.start("procedural generation " +  task);

        Random random = new Random();

        Set<Integer> seedSet = new HashSet<>();

        int retryCounter = sample.getSeed() < 0 ? 100 : 1;
        int seed = sample.getSeed();
        boolean success;

        String out = "";
        while(retryCounter-- > 0) {
            do {
                seed = sample.getSeed() < 0 ? random.nextInt(10000) : seed;
            } while (!seedSet.add(seed));

            success = model.run(seed, sample.getSampleLimit());

            if (success) {
                out = "%s-%s".formatted(sample.getSampleName(), seed);
                try {
                    model.save(out, getOutPath());
                    log.info("Procedural generation completed successfully");
                    break;
                } catch (IOException e) {
                    throw new IllegalStateException("Failed to save generated data", e);
                }
            } else {
                log.error("Procedural generation failed due to contradiction with seed {}", seed);
            }
        }

        stopWatch.stop();
        StopWatch.TaskInfo taskInfo = stopWatch.lastTaskInfo();
        log.info("Finished {} after {}s", taskInfo.getTaskName(), taskInfo.getTimeSeconds());

        return out;
    }

    /**
     * Creates an appropriate Model from defined in a sample
     * @param sample the sample to consider
     * @return a Model
     * @throws IOException if something went wrong while loading bitmaps
     */
    private Model getModel(SampleEntity sample) throws IOException {
        return switch (sample.getModelType()) {
            case SIMPLE -> createSimpleModel(sample);
            case SIMPLEID -> createSimpleIdModel(sample, loadExampleInput(sample.getSampleName().length() % 2), true);
            case OVERLAPPING -> createOverlappingModel(sample);
        };
    }

    //TODO: createModel functions in Model implementations themselves?
    /**
     * Creates a simpleTiledModel WFC-Model with specified parameters
     * @param sample the specified parameters
     * @return the SimpleTiledModel
     * @throws IOException if an error occurred while loading the tileset
     */
    private SimpleTiledModel createSimpleModel(SampleEntity sample) throws IOException {
        String name = sample.getName();
        int width = sample.getWidth();
        int height = sample.getHeight();
        boolean periodic = sample.isPeriodic();
        Heuristic heuristic = sample.getHeuristic();
        Tileset tileset = this.tilesetService.getTileset(name);
        Set<TileInformation> tiles = tileset.getTiles().stream().map(TileInformation::new).collect(Collectors.toSet());
        Set<NeighbourEntity> neighbours = tileset.getNeighbors();

        Map<String, Set<String>> neighbourMap = convertMap(neighbours);

        return new SimpleTiledModel(this.getTilesetPath(), name, width, height, periodic, false, heuristic, tiles, neighbourMap);
    }

    /**
     * Creates a simpleTiledModel WFC-Model with specified parameters
     * @param sample the specified parameters
     * @return the SimpleTiledModel
     * @throws IOException if an error occurred while loading the tileset
     */
    private OverlappingModel createOverlappingModel(SampleEntity sample) throws IOException {
        String name = sample.getName();
        int width = sample.getWidth();
        int height = sample.getHeight();
        boolean periodic = sample.isPeriodic();
        Heuristic heuristic = sample.getHeuristic();
        boolean periodicInput = sample.isPeriodicInput();

        return new OverlappingModel(this.getSamplePath(), name, sample.getN(), width, height, periodicInput, periodic, sample.getSymmetry(), sample.isGround(), heuristic);
    }

    /**
     * creates a simpleTiledIdModel WFC-Model with specified parameters.
     * @param sample the specified parameters
     * @param ids a 2D map of ids defining neighborhoods.
     * @param setWeights should the weights be set to their IDs?
     * @return the SimpleTiledModel
     */
    private SimpleTiledIdModel createSimpleIdModel(SampleEntity sample, List<List<Integer>> ids, boolean setWeights) {
        Set<IdTile> tiles = extractTileInformation(ids, sample.isPeriodicInput(), setWeights);
        return new SimpleTiledIdModel(sample.getWidth(), sample.getHeight(), sample.isPeriodic(), sample.getHeuristic(), tiles);
    }

    /**
     * Extracts the neighborhood information from an 2D Map of IDs
     * @param ids a 2D map of ids defining neighborhoods.
     * @param periodicInput is the input periodic?
     * @param setWeights should the weights be set to their IDs?
     * @return a set of IdTiles, defining the neighborhoods
     */
    private Set<IdTile> extractTileInformation(List<List<Integer>> ids, boolean periodicInput, boolean setWeights) {
        IdTileManager manager = new IdTileManager();
        Set<IdTile> tiles = new HashSet<>();

        int xSize = ids.getFirst().size();
        int ySize = ids.size();

        for (int y = 0; y < ySize; y++) {
            for (int x = 0; x < xSize; x++) {
                long id = ids.get(y).get(x);
                tiles.add(manager.getOrCreateTile(id));


                int leftX = x - 1;
                int rightX = x + 1;
                int topY = y - 1;
                int bottomY = y + 1;

                if (periodicInput) {
                    if (leftX < 0) leftX = leftX + xSize;
                    rightX %= xSize;

                    if (topY < 0) topY = topY + ySize;
                    bottomY %= ySize;
                }

                if (leftX >= 0) manager.addNeighbourTo(id, ids.get(y).get(leftX), 3);
                if (rightX < xSize) manager.addNeighbourTo(id, ids.get(y).get(rightX), 1);
                if (topY >= 0) manager.addNeighbourTo(id, ids.get(topY).get(x), 0);
                if (bottomY < ySize) manager.addNeighbourTo(id, ids.get(bottomY).get(x), 2);
            }
        }
        if (setWeights) {
            for (IdTile tile : tiles) {
                manager.setWeight(tile.getId(), tile.getId());
            }
        }

        return tiles;
    }

    /**
     * Converts a set of neighbors to a map of Strings to a set of Strings.
     * Compatible with {@link SimpleTiledModel}
     * @param neighbours the neighbors
     * @return a map compatible with the simple tiled model
     */
    private Map<String, Set<String>> convertMap(Set<NeighbourEntity> neighbours) {
        Map<String, Set<String>> map = new HashMap<>();

        for (NeighbourEntity left : neighbours) {
            Set<String> set = new HashSet<>();
            map.putIfAbsent(left.getName(), set);
            for (NeighbourEntity right : left.getNeighbours()) {
                set.add(right.getName());
            }
        }
        return map;
    }

    /**
     * Returns the used output path
     * @return the output path as Path
     */
    public Path getOutPath(){
        return EntryPoint.resourceDir.resolve(this.defaultOutPath);
    }

    /**
     * Returns the used tileset path
     * @return the tileset-path as Path
     */
    private Path getTilesetPath(){
        return EntryPoint.resourceDir.resolve(this.tilesetPath);
    }

    /**
     * Returns the used sample path
     * @return the sample-path as Path
     */
    private Path getSamplePath(){
        return EntryPoint.resourceDir.resolve(this.samplePath);
    }

    /**
     * loads an idSet from idsets. Should not be used, is hardcoded to load from a custom directory. Should be deleted
     * @param nr the idSet to use
     * @return the 2D Map stored in the set
     */
    private List<List<Integer>> loadExampleInput(int nr){
        String name = "test%d".formatted(nr);
        String path = "wfc/idsets/";

        try {
            return IdMapIO.load(EntryPoint.resourceDir.resolve(path), name);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Creates the output directory if it does not exist and returns it
     * @return the output directory
     */
    private  File createIfNotExists(){
        Path newDir = getOutPath();

        if (!Files.exists(newDir)){
            try {
                Files.createDirectories(newDir);
                log.info("New directory created: {}", newDir);
            } catch (IOException e){
                log.error("Error creating directory: {}", newDir, e);
            }
        }
        return newDir.toFile();
    }
}