import { useEffect, useRef } from 'react';
import { Client } from '@stomp/stompjs';
import SockJS from 'sockjs-client';

/**
 * useWebSocket
 *
 * Connects to Spring Boot's STOMP WebSocket endpoint and listens for
 * live call status updates pushed from the server.
 *
 * Spring Boot publishes to /topic/call-status whenever a call changes
 * state (active → hold → resolved).  Each message looks like:
 *   { callId: 3, status: "resolved" }
 *
 * @param {function} onStatusUpdate  Called with { callId, status } on each update
 */
export function useWebSocket(onStatusUpdate) {
  const clientRef       = useRef(null);
  const callbackRef     = useRef(onStatusUpdate);

  // Keep the callback ref current so the STOMP subscription always calls
  // the latest version without needing to reconnect.
  useEffect(() => {
    callbackRef.current = onStatusUpdate;
  }, [onStatusUpdate]);

  useEffect(() => {
    const wsUrl = process.env.REACT_APP_WS_URL || 'http://localhost:8080/ws';

    const client = new Client({
      webSocketFactory: () => new SockJS(wsUrl),
      reconnectDelay: 5000,

      onConnect: () => {
        console.log('[CallBridge WS] Connected to Spring Boot WebSocket');

        client.subscribe('/topic/call-status', (msg) => {
          try {
            const update = JSON.parse(msg.body);
            // update = { callId: number, status: "active" | "resolved" | "hold" }
            callbackRef.current(update);
          } catch (e) {
            console.warn('[CallBridge WS] Failed to parse status update', e);
          }
        });
      },

      onDisconnect: () => {
        console.log('[CallBridge WS] Disconnected');
      },

      onStompError: (frame) => {
        console.error('[CallBridge WS] STOMP error', frame);
      },
    });

    client.activate();
    clientRef.current = client;

    return () => {
      client.deactivate();
    };
  }, []); // Only runs once on mount
}
