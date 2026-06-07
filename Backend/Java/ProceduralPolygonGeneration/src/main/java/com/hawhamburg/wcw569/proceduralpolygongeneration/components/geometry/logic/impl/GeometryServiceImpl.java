package com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.logic.impl;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.adapter.api.FrontendAdapter;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.adapter.impl.FrontendAdapterImpl;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.logic.api.GeometryService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Service;

@Service
public class GeometryServiceImpl implements GeometryService {
    private static final Logger log = LogManager.getLogger(GeometryServiceImpl.class);
    private final FrontendAdapter frontendAdapter;

    public GeometryServiceImpl(FrontendAdapterImpl frontendAdapter) {
        this.frontendAdapter = frontendAdapter;
    }

    @Override
    public void testConnection(int responseID) {
        log.info("INCOMING CONNECTION SUCCESSFULLY RECEIVED WITH RESPONSE ID: {}", responseID);
        frontendAdapter.testConnection(responseID);
    }
}
