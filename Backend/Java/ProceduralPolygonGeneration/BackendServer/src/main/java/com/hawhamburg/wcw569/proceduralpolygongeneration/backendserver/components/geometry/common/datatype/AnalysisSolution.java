package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype;

import com.hawhamburg.wcw569.proceduralpolygongeneration.datastore.Sample;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.HalfEdgeMesh;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.generation.HalfEdgeMeshGenerator;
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
public class AnalysisSolution {
    private final StopWatch stopWatch = new StopWatch();

    @Getter
    private final HalfEdgeMesh generatedMesh;
    @Getter
    private final boolean isSimpleMesh;
    @Getter
    private final boolean remainsUnchanged;

    public AnalysisSolution(HalfEdgeMesh mesh, Sample sample, Path path, Class<? extends HalfEdgeMeshGenerator> generatorClass) {
        this.stopWatch.start();

        HalfEdgeMesh generatedMesh;
        try {
            HalfEdgeMeshGenerator generator = generatorClass.getConstructor(HalfEdgeMesh.class).newInstance(mesh);
            generatedMesh = generator.generate(sample, path);
        } catch (NoSuchMethodException | InvocationTargetException | InstantiationException | IllegalAccessException e) {
            this.stopWatch.stop();
            log.error("Error while instantiating HalfEdgeMeshGenerator", e);
            generatedMesh = null;
        } catch (ArithmeticException e) {
            this.stopWatch.stop();
            log.error("Error while generating Half Edge Mesh", e);
            generatedMesh = null;
        }

        this.generatedMesh = generatedMesh;

        this.isSimpleMesh = GeometryHelper.isSimpleMesh(generatedMesh);
        this.remainsUnchanged = mesh.equals(generatedMesh);
        this.stopWatch.stop();
    }

    public boolean isSuccessful(){
        return this.generatedMesh != null;
    }

    public long getGenerationTime(){
        return this.stopWatch.getTotalTimeMillis();
    }
}
