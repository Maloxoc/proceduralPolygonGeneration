package com.hawhamburg.wcw569.proceduralpolygongeneration.components.id_allocation.facade.api;

public interface ColorFacade {
    int getColor(long id);
    long registerColor(byte red, byte green, byte blue, byte alpha);
}
