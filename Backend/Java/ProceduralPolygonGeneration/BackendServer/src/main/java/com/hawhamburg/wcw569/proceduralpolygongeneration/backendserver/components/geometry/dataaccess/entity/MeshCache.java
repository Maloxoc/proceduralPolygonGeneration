package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.dataaccess.entity;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.halfEdgeMesh.HalfEdgeMesh;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

import java.io.*;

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

            oos.close();

        } catch (IOException e) {
            log.error("Could not serialize mesh: {}", e.getMessage());
            throw new RuntimeException(e);
        }
    }

    public MeshCache() {
        this.typeDescriptor = "not.specified";
        this.serializedMesh = new byte[0];
    }

    /**
     * Deserializes the serialized mesh
     * @return the deserialized mesh
     */
    public HalfEdgeMesh getMesh(){
        HalfEdgeMesh mesh;
        ByteArrayInputStream bis = new ByteArrayInputStream(this.serializedMesh);
        try {
            ObjectInputStream ois = new ObjectInputStream(bis);
            mesh = (HalfEdgeMesh) ois.readObject();

        } catch (IOException | ClassNotFoundException e){
            log.error("Could not deserialize mesh: {}", e.getMessage());
            throw new RuntimeException(e);
        }

        return mesh;
    }
}
