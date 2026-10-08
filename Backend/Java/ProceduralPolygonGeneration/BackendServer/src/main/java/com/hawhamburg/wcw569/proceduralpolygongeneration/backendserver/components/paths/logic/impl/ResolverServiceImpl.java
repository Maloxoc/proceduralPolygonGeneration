package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.paths.logic.impl;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.paths.logic.api.ResolverService;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.paths.logic.api.ResourceUnpackService;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.swing.filechooser.FileSystemView;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Service
class ResolverServiceImpl implements ResolverService {
    @Value("${path.base.internal}")
    private String internalBasePath;

    @Value("${path.base.external}")
    private String externalBasePath;

    @Value("${path.samples}")
    private String sampleImagePath;

    @Value("${path.tilesets}")
    private String tilesetsPath;

    @Value("${sample.load.preset}")
    private String samplePresetPath;

    @Value("${sample.load.custom}")
    private String customSamplePresetPath;

    @Value("${path.data}")
    private String dataPath;

    @Value("${path.out}")
    private String outPath;

    @Value("${path.unpacked}")
    private String unpackedPath;
    
    private Path absoluteExternalPath;
    private Path absoluteInternalPath;
    private Path absoluteOutPath;
    private final ResourceUnpackService resourceUnpackService;

    @Autowired
    public ResolverServiceImpl(ResourceUnpackService resourceUnpackService) {
        this.resourceUnpackService = resourceUnpackService;
    }

    @Override
    public Path getSamplePresetPath() {
        return this.absoluteInternalPath.resolve(this.samplePresetPath);
    }

    @Override
    public Path getSampleCustomPath() {
        return this.absoluteExternalPath.resolve(this.customSamplePresetPath);
    }

    @Override
    public Path getSampleImagePath() {
        return this.absoluteInternalPath.resolve(this.sampleImagePath);
    }

    @Override
    public Path getTilesetPath() {
        return this.absoluteInternalPath.resolve(this.tilesetsPath);
    }

    @Override
    public Path resolveOut(Path path) {
        return this.absoluteExternalPath.resolve(path);
    }

    @PostConstruct
    void init() throws IOException {
        if (absoluteExternalPath == null) {
            this.absoluteExternalPath = switch (this.dataPath){
                case "documents" -> FileSystemView.getFileSystemView().getDefaultDirectory().toPath().resolve(this.externalBasePath);
                case "home" -> FileSystemView.getFileSystemView().getHomeDirectory().toPath().resolve(this.externalBasePath);
                default -> throw new IllegalStateException("Unexpected value: " + this.dataPath);
            };
        }
        this.absoluteExternalPath = this.absoluteExternalPath.toAbsolutePath();
        this.absoluteInternalPath = this.absoluteExternalPath.resolve(this.unpackedPath);
        this.absoluteOutPath = this.absoluteExternalPath.resolve(this.outPath);

        createDirectories();

        Path sampleCustomPath = this.getSampleCustomPath();
        if (!Files.exists(sampleCustomPath)) Files.createFile(sampleCustomPath);

        this.resourceUnpackService.unpack(Path.of(this.internalBasePath), this.absoluteInternalPath);
    }

    /**
     * creates all necessary directories
     */
    private void createDirectories() throws IOException {
        this.createDirectory(this.absoluteExternalPath);
        this.createDirectory(this.absoluteInternalPath);
        this.createDirectory(this.absoluteOutPath);
    }

    private void createDirectory(Path path) throws IOException {
        if (!Files.exists(path) && !path.toFile().mkdirs()) throw new IOException("Directory " + path + " does not exist and cannot be created.");
    }
}
