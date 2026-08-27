package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.dataaccess.repo;


import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.dataaccess.entity.Edge;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Data-access-layer for Edge. Is a JPA Repository.
 */
public interface EdgeRepository extends JpaRepository<Edge, Long> {

    /**
     * Checks, if an edge with similar properties already exists
     * @param directionX the x component of the Edge-Vector
     * @param directionY the y component of the Edge-Vector
     * @param length the length of the Edge-Vector
     * @return true, if a similar edge within the bounds of threshold exists
     */
    boolean existsByDirectionXAndDirectionYAndLength(double directionX, double directionY, double length);
}
