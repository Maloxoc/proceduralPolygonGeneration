package com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.facade.api;

import java.util.List;

public interface AvailableImageFacade {
    List<String> getAvailableImageNames();
    byte[] getImage(String name);
}
