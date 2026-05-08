package com.example.demo.binance;

import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;
import java.net.URI;

public class BinanceWebSocketClient extends WebSocketClient {
    private final BinanceService handler;

    public BinanceWebSocketClient(URI uri, BinanceService handler) {
        super(uri);
        this.handler = handler;
    }

    @Override
    public void onOpen(ServerHandshake handshake) {
        System.out.println("✅ Connected to Binance WebSocket");
    }

    @Override
    public void onMessage(String message) {
        handler.handleMessage(message);
    }

    @Override
    public void onClose(int code, String reason, boolean remote) {
        System.out.println("❌ Connection closed: " + reason);
    }

    @Override
    public void onError(Exception ex) {
        ex.printStackTrace();
    }
}
