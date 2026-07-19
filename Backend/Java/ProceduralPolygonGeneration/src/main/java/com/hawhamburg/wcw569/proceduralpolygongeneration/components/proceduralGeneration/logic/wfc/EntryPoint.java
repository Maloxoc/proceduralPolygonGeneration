// Copyright (C) 2016 Maxim Gumin, The MIT License (MIT)

package com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.logic.wfc;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.dataaccess.entity.*;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.dataaccess.entity.IdTiles.IdTile;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.dataaccess.entity.IdTiles.IdTileFactory;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.logic.api.TilesetService;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.logic.wfc.helpers.BitmapHelper;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.logic.wfc.model.*;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.StopWatch;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;

/**
 * The entry point of an WFC generation. Determines what model to use and handles the outputs of WFC Models
 */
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

    /**
     * Runs WFC for a specified Sample
     * @param sample the sample to run
     * @return the name of the generated image
     * @throws IOException if an error occurred while saving the image
     */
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
        boolean periodicInput = sample.isPeriodicInput();
        Heuristic heuristic = sample.getHeuristic();

        Model model =
        switch (sample.getModelType()){
            case SIMPLE -> createSimpleModel(name, width, height, periodic, heuristic);
            case SIMPLEID -> createSimpleIdModel(sample.getSampleName(), width, height, periodic, periodicInput, heuristic);
            case OVERLAPPING -> new OverlappingModel(name, sample.getN(), width, height, periodicInput, periodic, sample.getSymmetry(), sample.isGround(), heuristic, bitmapHelper);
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
                out = "%s-%s".formatted(sample.getSampleName(), seed);
                model.save(out);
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

    /**
     * Creates a simpleTiledModel WFC-Model with specified parameters
     * @param name the name of the tileset
     * @param width the width in tiles
     * @param height the height in tiles
     * @param periodic is the output periodic?
     * @param heuristic the Heuristic to use
     * @return the SimpleTiledModel
     * @throws IOException if an error occurred while loading the tileset
     */
    private SimpleTiledModel createSimpleModel(String name, int width, int height, boolean periodic, Heuristic heuristic) throws IOException {
        Tileset tileset = tilesetService.getTileset(name);
        Set<TileInformation> tiles = tileset.getTiles().stream().map(TileInformation::new).collect(Collectors.toSet());
        Set<NeighbourEntity> neighbours = tileset.getNeighbors();

        return new SimpleTiledModel(name, width, height, periodic, false, heuristic, tiles, neighbours, this.bitmapHelper);
    }

    /**
     * Mocks the creation of a simpleTiledIdModel WFC-Model with specified parameters.
     * @param name currently: if contains multiple words, use the second example input. If not, use the first
     * @param width the width in tiles
     * @param height the height in tiles
     * @param periodic is the output periodic?
     * @param periodicInput is the input periodic?
     * @param heuristic the Heuristic to use
     * @return the SimpleTiledModel
     */
    private SimpleTiledIdModel createSimpleIdModel(String name, int width, int height, boolean periodic, boolean periodicInput, Heuristic heuristic) {
        String path = "wfc/idsets/";
        if (name.split("\\W").length == 1) {
            path += "test.txt";
        }
        else {
            path += "test2.txt";
        }

        IdTileFactory factory = new IdTileFactory();

        List<List<Integer>> ids = getIds(path);
        Set<IdTile> tiles = new HashSet<>();

        int xSize = ids.getFirst().size();
        int ySize = ids.size();

        for (int y = 0; y < ySize; y++) {
            for (int x = 0; x < xSize; x++) {
                long id = ids.get(y).get(x);
                tiles.add(factory.getOrCreateTile(id));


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

                if (leftX >= 0) factory.addNeighbourTo(id, ids.get(y).get(leftX), 3);
                if (rightX < xSize) factory.addNeighbourTo(id, ids.get(y).get(rightX), 1);
                if (topY >= 0) factory.addNeighbourTo(id, ids.get(topY).get(x), 0);
                if (leftX < ySize) factory.addNeighbourTo(id, ids.get(bottomY).get(x), 2);
            }
        }
        for (IdTile tile : tiles) {
            factory.setWeight(tile.getId(), tile.getId());
        }
        return new SimpleTiledIdModel(width, height, periodic, heuristic, tiles, this.bitmapHelper);
    }

    private static @NonNull List<List<Integer>> getIds(String path) {
        File file = new File(resourceDir.resolve(path).toFile().toURI());
        List<List<Integer>> ids = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                List<Integer> y = new ArrayList<>();
                ids.add(y);
                for (String nr : line.split(",")) {
                    y.add(Integer.parseInt(nr));
                }
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return ids;
    }

    /**
     * Creates the output directory if it does not exist and returns it
     * @return the output directory
     */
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