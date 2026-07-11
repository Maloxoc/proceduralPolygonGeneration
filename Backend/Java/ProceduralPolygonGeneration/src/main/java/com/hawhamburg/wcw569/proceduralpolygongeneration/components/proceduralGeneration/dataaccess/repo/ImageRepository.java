package com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.dataaccess.repo;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.dataaccess.entity.Image;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Data-access-layer for Images. Is a JPA Repository.
 */
public interface ImageRepository extends JpaRepository<Image, Long> {

    /*/**
     * finds an image by ID
     * @param id the ID to look for
     * @return the Image if it exists, null otherwise
     * /
    Image findById(long id);*/

    /**
     * finds an image by its name.
     * @param name name to look for
     * @return the Image if it exists, null otherwise
     */
    Image findByName(String name);

    /**
     * queries all images that do not contain a substring
     * @param name the substring to avoid
     * @return a list of all images not containing "name"
     */
    List<Image> findAllByNameNotContaining(String name);
}
