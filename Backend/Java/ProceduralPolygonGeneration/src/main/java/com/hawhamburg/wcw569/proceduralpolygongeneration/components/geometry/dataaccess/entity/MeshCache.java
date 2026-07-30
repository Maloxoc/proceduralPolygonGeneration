package com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.dataaccess.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;

/**
 * Entity for caching a single {@link HalfEdgeMesh}
 */
@Slf4j
@Entity
@Getter
@Setter
public class MeshCache {
    @Id
    @GeneratedValue
    @Setter(AccessLevel.NONE)
    private long id;

    // Maybe an Enum, but String descriptor
    // can be used for supertype collection
    // (e.g. all of the type "EdgeChain.Angle"
    // -> abs. angle representations and rel.
    // angle representations)
    private String typeDescriptor;

    @Lob
    @Column(columnDefinition = "BLOB")
    private byte[] serializedMesh;

    public MeshCache(HalfEdgeMesh mesh, String typeDescriptor) {
        this.typeDescriptor = typeDescriptor;

        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        try {
            ObjectOutputStream oos = new ObjectOutputStream(bos);
            oos.writeObject(mesh);
            oos.flush();
            this.serializedMesh = bos.toByteArray();
        } catch (IOException e) {
            log.error("Could not serialize mesh: {}", e.getMessage());
            throw new RuntimeException(e);
        }
    }

    public MeshCache() {
        this.typeDescriptor = "not.specified";
        this.serializedMesh = new byte[0];
    }
}
