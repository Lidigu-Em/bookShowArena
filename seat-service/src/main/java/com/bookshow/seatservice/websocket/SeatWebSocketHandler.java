package com.bookshow.seatservice.websocket;

import com.bookshow.seatservice.dto.SeatChangedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import tools.jackson.databind.ObjectMapper;

import java.net.URI;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component
@Slf4j
public class SeatWebSocketHandler extends TextWebSocketHandler {

    private final Map<String, Set<WebSocketSession>>
            sessions = new ConcurrentHashMap<>();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void afterConnectionEstablished(WebSocketSession session){
        String showId = extractShowId(session);
        if (showId != null){
            sessions.computeIfAbsent(showId, k -> ConcurrentHashMap.newKeySet()).add(session);

            log.info("websocket connected for show {}, total: {}", showId, sessions.get(showId).size());
        }

    }
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT,fallbackExecution = true)
    public void addSeatChanged(SeatChangedEvent event){

        String showId = String.valueOf(event.showId());
        Set<WebSocketSession> set = sessions.get(showId);

        if (set == null || set.isEmpty()) return;
        try {
            Map<String, Object> payload = Map.of(
                    "type", "SEAT_UPDATE",
                    "showId", event.showId(),
                    "seatNumber", event.seatNumber(),
                    "status", event.status()
            );
            String json = objectMapper.writeValueAsString(payload);
            TextMessage message = new TextMessage(json);
            for (WebSocketSession socketSession: set){
                if (socketSession.isOpen()){
                    try {
                        socketSession.sendMessage(message);
                    }catch (Exception e){
                        log.error("failed to send Websocket message", e);
                    }
                }
            }
            log.info("broadcast seat update: show= {}, seat= {}, status= {}"
                    ,event.showId(), event.seatNumber(), event.status());

        }catch (Exception e){
            log.error("error broadcasting seat change", e);

        }


    }
    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status){
        String showId = extractShowId(session);

        if (showId != null){
            Set<WebSocketSession> set = sessions.get(showId);
            if (set != null){
                set.remove(session);
                if (set.isEmpty()) sessions.remove(showId);
            }
        }
        log.info("websocket disconnected for show: {}", showId);


    }

    private String extractShowId(WebSocketSession session) {
        URI uri = session.getUri();
        if (uri == null) return null;

        String path = uri.getPath();

        String [] parts = path.split("/");
        return parts.length >= 4 ? parts[3] : null;
    }
}
