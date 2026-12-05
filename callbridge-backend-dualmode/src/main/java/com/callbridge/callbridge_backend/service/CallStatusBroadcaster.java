package com.callbridge.callbridge_backend.service;

import com.callbridge.callbridge_backend.dto.CallStatusMessage;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
public class CallStatusBroadcaster {
    private final SimpMessagingTemplate messagingTemplate;

    public CallStatusBroadcaster(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    public void publish(Long callId, String status, String action) {
        messagingTemplate.convertAndSend(
                "/topic/call-status",
                new CallStatusMessage(callId, status, action)
        );
    }
}
