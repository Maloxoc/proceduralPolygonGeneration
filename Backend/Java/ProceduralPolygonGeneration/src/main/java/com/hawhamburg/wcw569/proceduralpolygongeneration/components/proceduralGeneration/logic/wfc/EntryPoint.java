// Copyright (C) 2016 Maxim Gumin, The MIT License (MIT)

package com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.logic.wfc;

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
import java.util.ArrayList;
import java.util.Objects;
import java.util.Random;

@Slf4j
@Component
public class EntryPoint {
    private final File directory;
    private static final String defaultOutPath = "wfc/out/";
    private final static Path resourceDir = Paths.get("src/main/resources/");

    private int generationCounter = 0;
    private final BitmapHelper bitmapHelper;    // needed for correct image interaction

    @Autowired
    public EntryPoint(BitmapHelper bitmapHelper) {
        this.bitmapHelper = bitmapHelper;
        directory = createIfNotExists(defaultOutPath);
        Model.setDefaultOutPath(defaultOutPath);
    }

    // TODO: split run function into separate run functions
    public boolean run(Model.Available modelType, int seed, int size, int width, int height, boolean periodic, Heuristic heuristic, int N, boolean periodicInput, int symmetry, boolean ground, String name, int limit) throws IOException {
        generationCounter++;
        log.info("Starting procedural generation with WFC (Task {})",  generationCounter);

        StopWatch stopWatch = new StopWatch();
        stopWatch.start("procedural generation " +  generationCounter);

        log.info("Deleting previous outputs");
        for (File file : Objects.requireNonNull(directory.listFiles())){
            log.info("deleting file: {}", file.getAbsolutePath());
            //noinspection ResultOfMethodCallIgnored
            file.delete();
        }

        Random random = new Random();

        Model model =
        switch (modelType){
            case SIMPLE -> new SimpleTiledModel(name, width, height, periodic, true, heuristic, new ArrayList<>(), bitmapHelper);
            case OVERLAPPING -> new OverlappingModel(name, N, width, height, periodicInput, periodic, symmetry, ground, heuristic, bitmapHelper);
            case GRAPH -> {
                log.warn("GRAPH-Model not implemented yet");
                throw new RuntimeException("GRAPH-Model not implemented yet");
            }
        };

        seed = seed < 0 ? random.nextInt(10000) : seed;

        boolean success = model.run(seed, limit);
        if (success) {
            model.save("%s-%s.png".formatted(name, seed));
            log.info("Procedural generation completed successfully");
        }
        else {
            log.error("Procedural generation failed due to contradiction");
        }

        stopWatch.stop();
        StopWatch.TaskInfo taskInfo = stopWatch.lastTaskInfo();
        log.info("Finished {} after {}s", taskInfo.getTaskName(), taskInfo.getTimeSeconds());
        return success;
    }

    private  File createIfNotExists(String outPath){
        Path newDir = resourceDir.resolve(outPath);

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