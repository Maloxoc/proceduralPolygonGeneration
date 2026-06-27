package com.hawhamburg.wcw569.proceduralpolygongeneration.components.id_service_rename.dataaccess.repo;


import com.hawhamburg.wcw569.proceduralpolygongeneration.components.id_service_rename.dataaccess.entity.Edge;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Data-access-layer for Warnings. Is a JPA Repository.
 */
public interface EdgeRepository extends JpaRepository<Edge, Long> {

    /**
     * Checks, if an edge with similar properties already exists
     * @param directionX the x component of the Edge-Vector
     * @param directionY the y component of the Edge-Vector
     * @param length the length of the Edge-Vector
     * @param threshold a custom threshold value, properties within range are considered to be equal
     * @return true, if a similar edge within the bounds of threshold exists
     */
    @Query("SELECT COUNT(e) > 0 FROM Edge e WHERE " +
            "ABS(e.directionX - :directionX) < :threshold AND " +
            "ABS(e.directionY - :directionY) < :threshold AND " +
            "ABS(e.length - :length) < :threshold")
    boolean existsSimilarEdge(
            @Param("directionX") double directionX,
            @Param("directionY") double directionY,
            @Param("length") double length,
            @Param("threshold") double threshold
    );
}
