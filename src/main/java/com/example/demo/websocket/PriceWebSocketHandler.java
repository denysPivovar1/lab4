package com.example.demo.websocket;

import org.springframework.stereotype.Component;
import org.springframework.web.socket.*;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import com.example.demo.proto.CoinProto;

@Component
public class PriceWebSocketHandler extends TextWebSocketHandler {
    private final Set<WebSocketSession> sessions = ConcurrentHashMap.newKeySet();
    private final Map<WebSocketSession, Set<String>> userCoins = new ConcurrentHashMap<>();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        sessions.add(session);
        userCoins.put(session, new HashSet<>());
        System.out.println("Client connected: " + session.getId());
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        sessions.remove(session);
        System.out.println("Client disconnected: " + session.getId());
    }

    public void broadcast(String coin, String symbol, String price) {
        for (Map.Entry<WebSocketSession, Set<String>> entry : userCoins.entrySet()) {
            WebSocketSession session = entry.getKey();
            Set<String> coins = entry.getValue();

            if (!coins.contains(coin)) continue;

            try {
                if (session.isOpen()) {
                    CoinProto.CoinPrice msg =
                            CoinProto.CoinPrice.newBuilder()
                                    .setSymbol(symbol)
                                    .setPrice(price)
                                    .build();

                    session.sendMessage(new BinaryMessage(msg.toByteArray()));
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) {
        String payload = message.getPayload();

        Set<String> coins = Arrays.stream(payload.split(","))
                .map(String::trim)
                .map(String::toLowerCase)
                .map(c -> c + "usdt")
                .collect(Collectors.toSet());

        userCoins.put(session, coins);

        System.out.println("Client " + session.getId()
                + " subscribed to " + coins);
    }
}
