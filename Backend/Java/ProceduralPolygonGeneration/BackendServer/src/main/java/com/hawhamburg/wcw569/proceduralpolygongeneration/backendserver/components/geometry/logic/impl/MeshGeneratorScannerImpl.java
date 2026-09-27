package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.logic.impl;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.logic.api.MeshGeneratorScanner;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.generation.HalfEdgeMeshGenerator;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.hierarchicalNaming.TypeHierarchy;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.core.type.filter.AssignableTypeFilter;
import org.springframework.stereotype.Component;

import java.lang.reflect.Modifier;
import java.util.Collections;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Scans for concrete instances of {@link HalfEdgeMeshGenerator}
 * and stores their Class-references
 */
@Slf4j
@Component
public class MeshGeneratorScannerImpl implements MeshGeneratorScanner {
    private static final Class<?> CLASS_TO_SCAN_FOR = HalfEdgeMeshGenerator.class;

    private final Set<Class<? extends HalfEdgeMeshGenerator>> concreteMeshGenerators = new HashSet<>();

    @Override
    public Set<Class<? extends HalfEdgeMeshGenerator>> getConcreteMeshGenerators() {
        return Collections.unmodifiableSet(this.concreteMeshGenerators);
    }

    /**
     * Scans the class-path for subclasses of HalfEdgeMeshTransformer. All found concrete classes will be added to a set with the same representation.
     * Logs, if all subclasses of HalfEdgeMeshTransformer are annotated with {@link TypeHierarchy}
     */
    @PostConstruct
    private void scanClassPath() {
        ClassPathScanningCandidateComponentProvider scanner = new ClassPathScanningCandidateComponentProvider(false);

        //TODO: modify classpath filter
        scanner.addIncludeFilter(new AssignableTypeFilter(CLASS_TO_SCAN_FOR));
        Set<BeanDefinition> candidates = scanner.findCandidateComponents(CLASS_TO_SCAN_FOR.getPackageName());
        for (BeanDefinition candidate : candidates) {
            Class<? extends HalfEdgeMeshGenerator> clazz;
            try {
                Class<?> candidateClass = Class.forName(Objects.requireNonNull(candidate.getBeanClassName()));

                if (!CLASS_TO_SCAN_FOR.isAssignableFrom(candidateClass)) {
                    continue;
                }

                //Not really unchecked because of isAssignable directly above this statement
                //noinspection unchecked
                clazz = (Class<? extends HalfEdgeMeshGenerator>) candidateClass;
                if (!Modifier.isAbstract(clazz.getModifiers())) {
                    log.debug("Found concrete HalfEdgeMeshTransformer extension: {}", candidateClass.getSimpleName());

                    try {
                        this.concreteMeshGenerators.add(clazz);
                    } catch (IllegalArgumentException e) {
                        log.warn("Class collection failed for class: {} due to exception: {}", clazz.getName(), e.getMessage());
                        continue;
                    }
                }

                if (!AnnotationUtils.isAnnotationDeclaredLocally(TypeHierarchy.class, clazz)){
                    log.warn("{} is not annotated with @{}", clazz.getSimpleName(), TypeHierarchy.class.getSimpleName());
                }
            } catch (ClassNotFoundException e) {
                log.error("Cannot find class for {}", candidate.getBeanClassName());
            }
        }
    }
}
