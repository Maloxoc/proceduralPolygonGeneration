package com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.facade.api;

import java.io.IOException;
import java.util.List;

public interface AvailableImageFacade {
    List<String> getAvailableImageNames();
    byte[] getImage(String name);
    byte[] getImageFromIDArray(long[][] ids) throws IOException;
}
