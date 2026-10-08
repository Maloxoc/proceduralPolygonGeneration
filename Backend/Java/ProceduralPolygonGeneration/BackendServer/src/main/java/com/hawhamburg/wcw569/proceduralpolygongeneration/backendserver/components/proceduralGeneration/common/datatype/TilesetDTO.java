package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.common.datatype;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * DTO for Tilesets
 */
@Getter
@Setter
@NoArgsConstructor      //Needed for Spring
public class TilesetDTO {
    private String tilesetName;
    private boolean unique;

    public TilesetDTO(String name, boolean unique) {
        this.tilesetName = name;
        this.unique = unique;
    }
}
