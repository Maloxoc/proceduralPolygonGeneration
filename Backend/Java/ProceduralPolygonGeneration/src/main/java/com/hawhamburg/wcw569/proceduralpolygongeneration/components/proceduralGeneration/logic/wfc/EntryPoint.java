// Copyright (C) 2016 Maxim Gumin, The MIT License (MIT)

package com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.logic.wfc;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.dataaccess.entity.NeighbourEntity;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.dataaccess.entity.Sample;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.dataaccess.entity.Tile;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.dataaccess.entity.Tileset;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.logic.api.TilesetService;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.logic.wfc.helpers.BitmapHelper;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.logic.wfc.model.Heuristic;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.logic.wfc.model.Model;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.logic.wfc.model.OverlappingModel;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.logic.wfc.model.SimpleTiledModel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.StopWatch;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Component
public class EntryPoint {
    private static final String defaultOutPath = "wfc/out/";
    private final static Path resourceDir = Paths.get("src/main/resources/");

    private int generationCounter = 0;
    private final BitmapHelper bitmapHelper;    // needed for correct image interaction
    private final TilesetService tilesetService;

    @Autowired
    public EntryPoint(BitmapHelper bitmapHelper, TilesetService tilesetService) {
        this.bitmapHelper = bitmapHelper;
        this.tilesetService = tilesetService;
        File directory = createIfNotExists();
        Model.setDefaultOutPath(defaultOutPath);


        log.info("Deleting previous outputs");
        for (File file : Objects.requireNonNull(directory.listFiles())){
            log.info("deleting file: {}", file.getAbsolutePath());
            //noinspection ResultOfMethodCallIgnored
            file.delete();
        }
    }

    // TODO: split run function into separate run functions
    public String run(Sample sample) throws IOException {
        generationCounter++;
        log.info("Starting procedural generation with WFC (Task {})",  generationCounter);

        StopWatch stopWatch = new StopWatch();
        stopWatch.start("procedural generation " +  generationCounter);

        Random random = new Random();

        String name = sample.getName();
        int width = sample.getWidth();
        int height = sample.getHeight();
        boolean periodic = sample.isPeriodic();
        Heuristic heuristic = sample.getHeuristic();

        Model model =
        switch (sample.getModelType()){
            case SIMPLE -> createSimpleModel(name, width, height, periodic, heuristic, bitmapHelper);
            case OVERLAPPING -> new OverlappingModel(name, sample.getN(), width, height, sample.isPeriodicInput(), periodic, sample.getSymmetry(), sample.isGround(), heuristic, bitmapHelper);
            case GRAPH -> {
                log.warn("GRAPH-Model not implemented yet");
                throw new RuntimeException("GRAPH-Model not implemented yet");
            }
        };

        int retryCounter = sample.getSeed() < 0 ? 100 : 1;
        int seed = sample.getSeed();
        boolean success;

        String out = "";
        while(retryCounter-- > 0) {
            seed = sample.getSeed() < 0 ? random.nextInt(10000) : seed;

            success = model.run(seed, sample.getSampleLimit());

            if (success) {
                out = "%s-%s.png".formatted(sample.getSampleName(), seed);
                model.save(out);
                out = "%s-%s".formatted(sample.getSampleName(), seed);
                model.save(out + ".png");
                log.info("Procedural generation completed successfully");
                break;
            } else {
                log.error("Procedural generation failed due to contradiction with seed {}", seed);
            }
        }

        stopWatch.stop();
        StopWatch.TaskInfo taskInfo = stopWatch.lastTaskInfo();
        log.info("Finished {} after {}s", taskInfo.getTaskName(), taskInfo.getTimeSeconds());

        return out;
    }

    private SimpleTiledModel createSimpleModel(String name, int width, int height, boolean periodic, Heuristic heuristic, BitmapHelper bitmapHelper) throws IOException {
        Tileset tileset = tilesetService.getTileset(name);
        Set<Tile> tiles = tileset.getTiles().stream().map(Tile::new).collect(Collectors.toSet());
        Set<NeighbourEntity> neighbours = tileset.getNeighbors();

        return new SimpleTiledModel(name, width, height, periodic, false, heuristic, tiles, neighbours, bitmapHelper);
    }

    private  File createIfNotExists(){
        Path newDir = resourceDir.resolve(EntryPoint.defaultOutPath);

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

// TODO: clean up methods and Initializers, fix warnings, implement real Facade, testing, maybe sample-tests for overlapping and simple tiles