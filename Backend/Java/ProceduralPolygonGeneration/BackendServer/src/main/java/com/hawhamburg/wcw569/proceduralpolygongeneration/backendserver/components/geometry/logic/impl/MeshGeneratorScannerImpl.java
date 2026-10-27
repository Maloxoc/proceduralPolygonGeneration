package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.logic.impl;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.logic.api.MeshGeneratorScanner;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.generation.HalfEdgeMeshGenerator;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.hierarchicalNaming.TypeHierarchy;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.hierarchicalNaming.TypePath;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.core.type.filter.AssignableTypeFilter;
import org.springframework.stereotype.Component;

import java.lang.reflect.Modifier;
import java.util.*;

/**
 * Scans for concrete instances of {@link HalfEdgeMeshGenerator}
 * and stores their Class-references
 */
@Slf4j
@Component
public class MeshGeneratorScannerImpl implements MeshGeneratorScanner {
    private static final Class<?> CLASS_TO_SCAN_FOR = HalfEdgeMeshGenerator.class;

    private final Set<Class<? extends HalfEdgeMeshGenerator>> concreteMeshGenerators = new HashSet<>();
    private final Map<String, Class<? extends HalfEdgeMeshGenerator>> descriptorToGenerator = new HashMap<>();

    @Override
    public Set<Class<? extends HalfEdgeMeshGenerator>> getConcreteMeshGenerators() {
        return Collections.unmodifiableSet(this.concreteMeshGenerators);
    }

    @Override
    public Class<? extends HalfEdgeMeshGenerator> getMeshGenerator(String generatorDescriptor) throws NoSuchElementException {
        Class<? extends HalfEdgeMeshGenerator> generator = this.descriptorToGenerator.get(generatorDescriptor);
        if (generator == null) throw new NoSuchElementException("No generator found for " + generatorDescriptor);
        return generator;
    }

    /**
     * Scans the class-path for subclasses of {@link HalfEdgeMeshGenerator}. All found concrete classes will be added to a set.
     * Checks, if all subclasses are annotated with {@link TypeHierarchy}
     */
    @PostConstruct
    private void scanClassPath() {
        ClassPathScanningCandidateComponentProvider scanner = new ClassPathScanningCandidateComponentProvider(false);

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
                        String descriptor = TypePath.of(clazz).toString();
                        if (this.descriptorToGenerator.containsKey(descriptor) && !this.descriptorToGenerator.get(descriptor).equals(clazz)) throw new IllegalArgumentException("Duplicate descriptor: " + descriptor);
                        this.concreteMeshGenerators.add(clazz);
                        this.descriptorToGenerator.put(descriptor, clazz);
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
