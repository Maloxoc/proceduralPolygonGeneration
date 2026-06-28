package com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.dataaccess.repo;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.dataaccess.entity.Image;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.data.jpa.repository.JpaRepository;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;

public interface ImageRepository extends JpaRepository<Image, Long> {
    Image findByName(String name);
    boolean existsByName(String name);
}
