package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.config.startup;

import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.core.io.support.ResourcePatternResolver;

import java.io.IOException;

/**
 * Loads resources on startup
 */
public abstract class WFCResourceLoader implements SmartInitializingSingleton {
    @Value("${image.base.path}")
    protected String basePath;
    final ResourcePatternResolver resolver;

    public WFCResourceLoader(){
        this.resolver = new PathMatchingResourcePatternResolver();
    }

    /**
     * Loads resources from directories specified in application.properties
     */
    @Override
    public abstract void afterSingletonsInstantiated();

    /**
     * Loads all resources in the specified location
     * @param location the location to scan for resources
     * @throws IOException if an error occurred while loading a resource
     */
    abstract protected void loadFrom(String location) throws IOException;
}
