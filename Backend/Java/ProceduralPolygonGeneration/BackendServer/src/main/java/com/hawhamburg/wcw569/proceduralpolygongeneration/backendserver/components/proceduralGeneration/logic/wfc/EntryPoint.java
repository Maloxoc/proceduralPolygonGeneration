// Copyright (C) 2016 Maxim Gumin, The MIT License (MIT)

package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.logic.wfc;

import com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.wfc.model.Heuristic;
import com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.wfc.model.Model;
import com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.wfc.model.OverlappingModel;
import com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.wfc.model.SimpleTiledModel;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.paths.logic.api.PathService;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.dataaccess.entity.NeighbourEntity;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.dataaccess.entity.SampleEntity;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.dataaccess.entity.Tileset;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.logic.api.TilesetService;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastore.TileInformation;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.FileSystemUtils;
import org.springframework.util.StopWatch;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * The entry point of an WFC generation. Determines what model to use and handles the outputs of WFC Models.
 * Loosely related to the original WFC implementation: <a href="https://github.com/mxgmn/WaveFunctionCollapse/blob/master/Program.cs">Program.cs</a>
 */
@Slf4j
@Component
public class EntryPoint {
    private int generationCounter = 0;
    private final TilesetService tilesetService;
    private final PathService pathService;

    @Autowired
    public EntryPoint(TilesetService tilesetService, PathService pathService) {
        this.tilesetService = tilesetService;
        this.pathService = pathService;
    }

    @PostConstruct
    private void setUpDirectories(){
        File imageDirectory = this.pathService.getImageOutDirectory().toFile();

        log.info("Deleting previous outputs");
        for (File file : Objects.requireNonNull(imageDirectory.listFiles())){
            log.info("deleting: {}", file.getAbsolutePath());
            boolean deleted = FileSystemUtils.deleteRecursively(file);
            if (!deleted) log.warn("failed to delete file: {}", file.getAbsolutePath());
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
                    model.save(out, this.pathService.getImageOutDirectory());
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
            case OVERLAPPING -> createOverlappingModel(sample);
            default -> {
                log.warn("unsupported model type: {}", sample.getModelType());
                throw new IllegalArgumentException("unsupported model type");
            }
        };
    }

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

        return new SimpleTiledModel(this.pathService.getTilesetPath(), name, width, height, periodic, false, heuristic, tiles, neighbourMap);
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

        return new OverlappingModel(this.pathService.getSampleImagePath(), name, sample.getN(), width, height, periodicInput, periodic, sample.getSymmetry(), sample.isGround(), heuristic);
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
}