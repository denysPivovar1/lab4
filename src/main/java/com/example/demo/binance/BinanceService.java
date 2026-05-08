package com.example.demo.binance;

import com.example.demo.websocket.PriceWebSocketHandler;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import java.net.URI;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class BinanceService {
    private BinanceWebSocketClient client;
    private final ObjectMapper mapper = new ObjectMapper();
    private final PriceWebSocketHandler webSocketHandler;
    private static final List<String> SUPPORTED_COINS = List.of(
            "btcusdt",
            "ethusdt",
            "bnbusdt",
            "solusdt",
            "adausdt",
            "xrpusdt",
            "enjusdt",
            "ltcusdt",
            "trxusdt",
            "fetusdt"
    );

    public BinanceService(PriceWebSocketHandler webSocketHandler) {
        this.webSocketHandler = webSocketHandler;
    }

    @PostConstruct
    public void connect() {
        String streams = SUPPORTED_COINS.stream()
                .map(c -> c + "@trade")
                .collect(Collectors.joining("/"));

        try {
            String url = "wss://stream.binance.com:9443/stream?streams=" + streams;
            client = new BinanceWebSocketClient(new URI(url), this);
            client.connect();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void handleMessage(String message) {
        try {
            JsonNode root = mapper.readTree(message);
            JsonNode data = root.path("data");

            String symbol = data.get("s").asText().toLowerCase();
            String symbolMod = symbol.replace("usdt", "").toUpperCase();
            String price = String.format("%.2f", data.get("p").asDouble());

            webSocketHandler.broadcast(symbol, symbolMod, price);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
