package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.analysis.common.datatype;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.helper.data.logging.annotations.LogField;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.helper.data.logging.annotations.LogMethod;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastore.PolygonSample;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.HalfEdgeMesh;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.generation.HalfEdgeMeshGenerator;
import com.hawhamburg.wcw569.proceduralpolygongeneration.exception.FailedGenerationException;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.numberUtils.geometry.GeometryHelper;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StopWatch;

import java.lang.reflect.InvocationTargetException;
import java.nio.file.Path;

/**
 * Stores data gathered by generating a new mesh
 */
@Slf4j
public class AnalysisTaskData {
    @Getter
    private final HalfEdgeMesh generatedMesh;
    @Getter
    @LogField
    private final boolean isSimpleMesh;
    @Getter
    @LogField
    private final boolean remainsUnchanged;

    @Getter
    @LogField
    private final long generationTime;

    @Getter
    @LogField
    private final int initialSizeVertices;

    @Getter
    @LogField
    private final int initialSizeEdges;

    @Getter
    @LogField
    private final int finalSizeVertices;

    @Getter
    @LogField
    private final int finalSizeEdges;

    public AnalysisTaskData(HalfEdgeMesh mesh, PolygonSample sample, Path path, Class<? extends HalfEdgeMeshGenerator> generatorClass) {
        StopWatch stopWatch = new StopWatch();
        stopWatch.start();

        this.initialSizeVertices = mesh.getVertices().size();
        this.initialSizeEdges = mesh.getEdges().size();

        HalfEdgeMesh generatedMesh;
        try {
            HalfEdgeMeshGenerator generator = generatorClass.getConstructor(HalfEdgeMesh.class).newInstance(mesh);
            generatedMesh = generator.generate(sample, path);
        } catch (NoSuchMethodException | InvocationTargetException | InstantiationException | IllegalAccessException |
                 FailedGenerationException e) {
            log.debug("Error while instantiating HalfEdgeMeshGenerator", e);
            generatedMesh = null;
        }

        this.generatedMesh = generatedMesh;

        this.isSimpleMesh = GeometryHelper.isSimpleMesh(generatedMesh);
        this.remainsUnchanged = mesh.equals(generatedMesh);
        stopWatch.stop();
        this.generationTime = stopWatch.getTotalTimeMillis();

        if (this.generatedMesh != null) {
            this.finalSizeVertices = generatedMesh.getVertices().size();
            this.finalSizeEdges = generatedMesh.getEdges().size();
        } else  {
            this.finalSizeVertices = Integer.MIN_VALUE;
            this.finalSizeEdges = Integer.MIN_VALUE;
        }
    }

    @LogMethod(order = -1)
    public boolean isSuccessful(){
        return this.generatedMesh != null;
    }
}
