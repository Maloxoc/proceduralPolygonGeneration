package com.hawhamburg.wcw569.proceduralpolygongeneration.config.startup;

import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;

import java.io.IOException;

public abstract class WFCResourceLoader implements CommandLineRunner {
    @Value("${image.base.path}")
    protected String basePath;

    @Override
    public abstract void run(String @NonNull ... args) throws IOException;
    abstract protected void loadFrom(String location) throws IOException;
}
