package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.paths.logic.impl;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.paths.logic.api.PathService;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.paths.logic.api.ResourceUnpackService;
import jakarta.annotation.PostConstruct;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.swing.filechooser.FileSystemView;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
class PathServiceImpl implements PathService {
    @Value("${path.base.extracted}")
    private String extractedBasePath;

    @Value("${path.base.generated}")
    private String generatedBasePath;

    @Value("${path.samples}")
    private String sampleImagePath;

    @Value("${path.tilesets}")
    private String tilesetsPath;

    @Value("${path.data}")
    private String dataPath;

    @Value("${path.out.images}")
    private String imageOutPath;

    @Value("${path.out.data}")
    private String dataOutPath;

    @Value("${path.out.zip}")
    private String zipOutPath;

    @Value("${path.unpacked}")
    private String unpackedPath;

    private Path relativeBasePath;
    private Path absoluteGeneratedPath;
    private Path absoluteExtractedPath;
    private Path absoluteImagePath;
    private Path absoluteZIPPath;
    private Path absoluteDataPath;
    private final ResourceUnpackService resourceUnpackService;

    @Autowired
    public PathServiceImpl(ResourceUnpackService resourceUnpackService) {
        this.resourceUnpackService = resourceUnpackService;
    }

    @Override
    public Path getSampleImagePath() {
        return this.absoluteExtractedPath.resolve(this.sampleImagePath);
    }

    @Override
    public Path getTilesetPath() {
        return this.absoluteExtractedPath.resolve(this.tilesetsPath);
    }

    @Override
    public Path getImageOutDirectory() {
        return this.absoluteImagePath;
    }

    @Override
    public Path getDataOutDirectory() {
        return this.absoluteDataPath;
    }

    @Override
    public Path getZIPOutDirectory() {
        return this.absoluteZIPPath;
    }

    @Override
    public Path resolveUnpackedPath(Path path) {
        if (startsWithAnyOfBasePath(path)) path = this.relativeBasePath.relativize(path);
        return this.absoluteExtractedPath.resolve(path);
    }

    /**
     * Checks a path, if it starts with any part of the relative base pattern
     * @param path the path to check
     * @return true, if the path uses part of the base path
     */
    private boolean startsWithAnyOfBasePath(Path path) {
        if (path.startsWith(this.relativeBasePath)) return true;

        Path toCheck = this.relativeBasePath;
        int bound = toCheck.getNameCount();
        while (bound > 1) {
            toCheck = toCheck.subpath(1, bound--);
            if (path.startsWith(toCheck)) return true;
        }
        return false;
    }

    @Override
    public boolean safeImagePath(@NonNull String toCheck) {
        return this.isSafe(Path.of(this.imageOutPath, toCheck));
    }

    @Override
    public boolean safeDataPath(@NonNull String toCheck) {
        return this.isSafe(Path.of(this.imageOutPath, toCheck));
    }

    @Override
    public boolean isSafe(@NonNull Path toCheck) {
        Path normalized = toCheck.normalize();
        if (normalized.isAbsolute()) return false;

        return !normalized.startsWith(Path.of(".."));
    }

    /**
     * Converts <code>LocalDateTime.now()</code> into a String that can be used in files
     * @return the converted datetime-string
     */
    @Override
    public String getUniqueName() {
        LocalDateTime now = LocalDateTime.now();
        return now.format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss.SSS"));
    }

    @PostConstruct
    void init() throws IOException {
        if (absoluteGeneratedPath == null) {
            this.absoluteGeneratedPath = switch (this.dataPath){
                case "documents" -> FileSystemView.getFileSystemView().getDefaultDirectory().toPath().resolve(this.generatedBasePath);
                case "home" -> FileSystemView.getFileSystemView().getHomeDirectory().toPath().resolve(this.generatedBasePath);
                default -> throw new IllegalStateException("Unexpected value: " + this.dataPath);
            };
        }

        this.relativeBasePath = Path.of(this.extractedBasePath);
        this.absoluteGeneratedPath = this.absoluteGeneratedPath.toAbsolutePath();
        this.absoluteExtractedPath = this.absoluteGeneratedPath.resolve(this.unpackedPath).resolve(this.extractedBasePath);
        this.absoluteImagePath = this.absoluteGeneratedPath.resolve(this.imageOutPath);
        this.absoluteZIPPath = this.absoluteGeneratedPath.resolve(this.zipOutPath);
        this.absoluteDataPath = this.absoluteGeneratedPath.resolve(this.dataOutPath);

        createDirectories();

        this.resourceUnpackService.unpack(Path.of(this.extractedBasePath), this.absoluteExtractedPath.getParent());
    }

    /**
     * creates all necessary directories
     */
    private void createDirectories() throws IOException {
        this.createDirectory(this.absoluteGeneratedPath);
        this.createDirectory(this.absoluteExtractedPath);
        this.createDirectory(this.absoluteImagePath);
        this.createDirectory(this.absoluteZIPPath);
    }

    /**
     * Creates a single directory at a specified location, if it does not exist
     * @param path the path to the directory
     * @throws IOException if the directory can not be created and does not exist
     */
    private void createDirectory(Path path) throws IOException {
        if (!Files.exists(path) && !path.toFile().mkdirs()) throw new IOException("Directory " + path + " does not exist and cannot be created.");
    }
}
