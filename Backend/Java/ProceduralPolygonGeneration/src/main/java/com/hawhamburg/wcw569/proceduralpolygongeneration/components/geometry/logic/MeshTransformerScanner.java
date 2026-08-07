package com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.logic;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.halfEdgeMesh.HalfEdgeMeshTransformer;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.helper.hierarchicalNaming.TypeHierarchy;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.core.type.filter.AssignableTypeFilter;
import org.springframework.stereotype.Component;

import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Scans for concrete instances of {@link com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.halfEdgeMesh.HalfEdgeMeshTransformer}
 * and stores their Class-references
 */
@Slf4j
@Component
public class MeshTransformerScanner {
    private final Map<Class<?>, Set<Class<? extends HalfEdgeMeshTransformer<?>>>> concreteMeshTransformers = new HashMap<>();

    /**
     * Returns a set of all concrete subclasses of the HalfEdgeMeshTransformer class with a given representation
     * @param representationType how the Mesh is represented in the transformer
     * @return a set of all known concrete subclasses of HalfEdgeMeshTransformer with a certain representation. If the representation is unknown, an empty set is returned
     */
    public Set<Class<? extends HalfEdgeMeshTransformer<?>>> getConcreteMeshTransformersForClass(Class<?> representationType) {
        return Collections.unmodifiableSet(this.concreteMeshTransformers.get(representationType));
    }

    public <T extends HalfEdgeMeshTransformer<R>, R> Set<Class<T>> getConcreteMeshTransformersForClassAs(Class<R> representationType, Class<T> targetType){
        // No unchecked cast here because filter(isAssignable...) already removes uncastable elements
        //noinspection unchecked
        return this.getConcreteMeshTransformersForClass(representationType)
                .stream()
                .filter(targetType::isAssignableFrom)
                .map(c -> (Class<T>) c)
                .collect(Collectors.toSet());
    }

    /**
     * Scans the class-path for subclasses of HalfEdgeMeshTransformer. All found concrete classes will be added to a set with the same representation.
     * Logs, if all subclasses of HalfEdgeMeshTransformer are annotated with {@link com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.helper.hierarchicalNaming.TypeHierarchy}
     */
    @PostConstruct
    private void scanClassPath() {
        ClassPathScanningCandidateComponentProvider scanner = new ClassPathScanningCandidateComponentProvider(false);

        scanner.addIncludeFilter(new AssignableTypeFilter(HalfEdgeMeshTransformer.class));

        Set<BeanDefinition> candidates = scanner.findCandidateComponents(HalfEdgeMeshTransformer.class.getPackageName());
        for (BeanDefinition candidate : candidates) {
            Class<? extends HalfEdgeMeshTransformer<?>> clazz;
            try {
                Class<?> candidateClass = Class.forName(Objects.requireNonNull(candidate.getBeanClassName()));

                if (!HalfEdgeMeshTransformer.class.isAssignableFrom(candidateClass)) {
                    continue;
                }

                //Not really unchecked because of isAssignable directly above this statement
                //noinspection unchecked
                clazz = (Class<? extends HalfEdgeMeshTransformer<?>>) candidateClass;
                if (!Modifier.isAbstract(clazz.getModifiers())) {
                    log.debug("Found concrete HalfEdgeMeshTransformer extension: {}", candidateClass.getSimpleName());

                    try {
                        Class<?> representationType = this.getRepresentationClass(clazz);
                        this.concreteMeshTransformers.putIfAbsent(representationType, new HashSet<>());
                        this.concreteMeshTransformers.get(representationType).add(clazz);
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

    /**
     * Retrieves the concrete representation type of the HalfEdgeMeshTransformer (the generic type used for this instance)
     * @param scanClass the class to retrieve the representation type for
     * @return the representation class or null, if an error occurred
     */
    private Class<?> getRepresentationClass(Class<?> scanClass) {
        Class<?> clazz = scanClass;
        log.debug("Retrieving representation for {}", clazz.getSimpleName());

        if (clazz == HalfEdgeMeshTransformer.class){
            log.warn("HalfEdgeMeshTransformer is too abstract to be processed");
            throw new RuntimeException("HalfEdgeMeshTransformer is too abstract to be processed");
        }

        while (clazz.getSuperclass() != HalfEdgeMeshTransformer.class && clazz.getSuperclass() != Object.class) {
            clazz = clazz.getSuperclass();
        }

        if (clazz == Object.class) {
            log.error("{} is not a HalfEdgeMeshTransformer", scanClass.getSimpleName());
            throw new IllegalStateException("%s is not a HalfEdgeMeshTransformer".formatted(scanClass.getSimpleName()));
        }

        Type genericSuperclass = clazz.getGenericSuperclass();

        if (!(genericSuperclass instanceof ParameterizedType parameterizedType)){
            log.error("{} has no parametrized Superclass", clazz.getSimpleName());
            throw new IllegalStateException("%s has no parametrized Superclass".formatted(clazz.getSimpleName()));
        }

        Type[] actualTypeArguments = parameterizedType.getActualTypeArguments();
        if (actualTypeArguments.length != 1){
            log.error("{} has not exactly one Type (has {})", clazz.getSimpleName(), actualTypeArguments.length);
            throw new IllegalArgumentException("%s has not exactly one Type (has %d)".formatted(clazz.getSimpleName(), actualTypeArguments.length));
        }

        Type typeArgument = actualTypeArguments[0];
        if (!(typeArgument instanceof Class)){
            log.error("{} is not a Class", typeArgument);
            throw new IllegalArgumentException("%s is not a Class".formatted(typeArgument));
        }

        return (Class<?>) typeArgument;
    }
}
