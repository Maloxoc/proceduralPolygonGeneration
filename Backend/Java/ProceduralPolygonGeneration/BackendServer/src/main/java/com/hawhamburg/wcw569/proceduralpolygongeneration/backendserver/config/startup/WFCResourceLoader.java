package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.config.startup;

import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.core.io.support.ResourcePatternResolver;

import java.io.IOException;

/**
 * Loads resources on startup
 */
public abstract class WFCResourceLoader implements CommandLineRunner {
    @Value("${image.base.path}")
    protected String basePath;
    protected final ResourcePatternResolver resolver;

    public WFCResourceLoader(){
        this.resolver = new PathMatchingResourcePatternResolver();
    }

    /**
     * Loads resources from directories specified in application.properties
     * @param args incoming main method arguments
     * @throws IOException if an error occurred while loading a resources
     */
    @Override
    public abstract void run(String @NonNull ... args) throws IOException;

    /**
     * Loads all resources in the specified location
     * @param location the location to scan for resources
     * @throws IOException if an error occurred while loading a resource
     */
    abstract protected void loadFrom(String location) throws IOException;
}
