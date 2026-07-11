package com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.adapter.impl;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.adapter.api.FrontendAdapter;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.adapter.api.FrontendCommunication;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


/**
 * Implementation for FrontendAdapter. Handles Backend -> Frontend Communication
 */
@Service
@Slf4j
public class FrontendAdapterImpl implements FrontendAdapter {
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
