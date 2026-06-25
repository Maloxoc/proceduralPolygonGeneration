package com.hawhamburg.wcw569.proceduralpolygongeneration.components.id_service_rename.dataaccess.repo;


import com.hawhamburg.wcw569.proceduralpolygongeneration.components.id_service_rename.dataaccess.entity.Edge;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Data-access-layer for Warnings. Is a JPA Repository.
 */
public interface EdgeRepository extends JpaRepository<Edge, Long> {
}
