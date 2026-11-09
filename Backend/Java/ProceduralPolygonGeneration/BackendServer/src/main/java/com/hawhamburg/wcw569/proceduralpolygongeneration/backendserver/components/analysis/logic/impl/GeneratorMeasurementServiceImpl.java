package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.analysis.logic.impl;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.analysis.logic.api.GeneratorMeasurementService;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.analysis.common.datatype.AnalysisTaskData;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.analysis.common.datatype.helper.TimeSum;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.dataaccess.entity.SampleEntity;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.helper.data.logging.concrete.CSVDataLogger;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.HalfEdgeMesh;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.generation.HalfEdgeMeshGenerator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StopWatch;

import java.io.IOException;
import java.nio.file.Path;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

@Slf4j
@Service
class GeneratorMeasurementServiceImpl implements GeneratorMeasurementService {

    @Override
    //TODO: Analysieren, was mit und ohne Globalem Constraint passiert
    public HalfEdgeMesh analyzeGenerator(Class<? extends HalfEdgeMeshGenerator> halfEdgeMeshGenerator, Path dataPath, Path imagePath, int runs, HalfEdgeMesh template, SampleEntity sample) {
        log.info("analysing performance of generation");
        sample.setSampleName(halfEdgeMeshGenerator.getSimpleName() + "/" + sample.getSampleName());

        int threads = Runtime.getRuntime().availableProcessors();

        StopWatch stopWatch = new StopWatch();
        stopWatch.start();


        List<Future<AnalysisTaskData>> futures = new ArrayList<>(runs);

        try (ExecutorService executorService = Executors.newFixedThreadPool(threads)) {
            for (int i = 0; i < runs; i++) {
                futures.add(executorService.submit(() -> {
                    SampleEntity copy = sample.copy();
                    copy.setSampleName(sample.getSampleName() + UUID.randomUUID());
                    return new AnalysisTaskData(template, copy, imagePath, halfEdgeMeshGenerator);
                }));
            }
        }


        int iterationCounter = 0;
        int simpleCount = 0;
        int unchangedCount = 0;
        double maxSize = 0;

        TimeSum successfulTime = new TimeSum("successful execution time");
        TimeSum simpleTime = new TimeSum("generation time for simple generations");
        TimeSum changedTime = new TimeSum("generation time for changed, simple meshes");

        HalfEdgeMesh lastGeneratedMesh = null;
        HalfEdgeMesh lastGeneratedChangedSimpleMesh = null;

        try (CSVDataLogger<AnalysisTaskData> logger = new CSVDataLogger<>(dataPath, AnalysisTaskData.class)) {
            for (Future<AnalysisTaskData> future : futures) {
                AnalysisTaskData current = future.get();
                logger.log(current);
                if (!current.isSuccessful()) continue;
                iterationCounter++;
                successfulTime.addTime(current.getGenerationTime());

                if (!current.isSimpleMesh()) continue;
                simpleCount++;
                lastGeneratedMesh = current.getGeneratedMesh();
                simpleTime.addTime(current.getGenerationTime());

                if (current.isRemainsUnchanged()) unchangedCount++;
                else {
                    changedTime.addTime(current.getGenerationTime());
                    if (maxSize < current.getSizePercentageVertices()){
                        maxSize = current.getSizePercentageVertices();
                        lastGeneratedChangedSimpleMesh = current.getGeneratedMesh();
                    }
                }
            }
        } catch (ExecutionException e) {
            throw new IllegalStateException("Interrupted while waiting for generation tasks", e);
        } catch (InterruptedException e) {
            throw new IllegalStateException("Generation task failed", e.getCause());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }


        stopWatch.stop();

        DecimalFormat df = new DecimalFormat("#.##");
        log.info("stopped generation after {} ms", stopWatch.getTotalTimeMillis());
        log.info("{} of {} generations were successful ({}%)", iterationCounter, runs, df.format((double) iterationCounter / runs * 100.0));
        log.info("{} of {} generated meshes are completely simple ({}%)", simpleCount, iterationCounter, df.format((double) simpleCount / iterationCounter * 100.0));
        log.info("{} of {} simple meshes remain unchanged ({}%)", unchangedCount, simpleCount, df.format((double) unchangedCount / simpleCount * 100.0));
        log.info("{}", successfulTime);
        log.info("{}", simpleTime);
        log.info("{}", changedTime);
        return lastGeneratedChangedSimpleMesh != null ? lastGeneratedChangedSimpleMesh : lastGeneratedMesh;
    }
}
