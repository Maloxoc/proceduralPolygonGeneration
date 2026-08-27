package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.common.datatype;

import lombok.Getter;
import lombok.Setter;

/**
 * DTO for Image Presets
 */
@Getter
@Setter
public class ImagePresetDTO {
    private String presetName;
    private boolean standalone;
}
