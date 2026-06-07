package com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.adapter.impl;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.adapter.api.FrontendAdapter;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.adapter.api.FrontendCommunication;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class FrontendAdapterImpl implements FrontendAdapter {
    private static final Logger log = LogManager.getLogger(FrontendAdapterImpl.class);
    private final FrontendCommunication frontendCommunicator;

    @Autowired
    public FrontendAdapterImpl(FrontendCommunication frontendCommunicator) {
        this.frontendCommunicator = frontendCommunicator;
    }

    @Override
    public void testConnection(int responseID) {
        log.info("TESTING OUTGOING CONNECTION WITH RESPONSE ID: {}", responseID);
        frontendCommunicator.sendTestConnection(responseID);
    }
}
