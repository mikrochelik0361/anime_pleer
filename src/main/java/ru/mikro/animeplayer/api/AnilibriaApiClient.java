package ru.mikro.animeplayer.api;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.HashMap;
import java.util.Map;

public class AnilibriaApiClient {

    private static final String API_URL = "https://api.anilibria.tv/v3/title?id=";
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public AnilibriaApiClient() {
        this.httpClient = HttpClient.newBuilder().build();
        this.objectMapper = new ObjectMapper();
    }

    /**
     * Запрашивает у AniLibria плеер для релиза и собирает ссылки HLS (.m3u8) для каждой серии.
     * @param anilibriaId ID тайтла в AniLibria
     * @return Карта вида: [Номер серии -> Ссылка на стрим .m3u8]
     */
    public Map<Integer, String> getEpisodesStreams(int anilibriaId) {
        Map<Integer, String> streams = new HashMap<>();
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(API_URL + anilibriaId))
                    .timeout(java.time.Duration.ofSeconds(5)) // ТАЙМ-АУТ 5 СЕКУНД: если сервер не ответит за 5 секунд, запрос прервется
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                System.err.println("API Error status: " + response.statusCode());
                return streams;
            }

            JsonNode root = objectMapper.readTree(response.body());

            // API v3 может возвращать объект или массив с объектом
            JsonNode titleNode = root.isArray() ? root.get(0) : root;
            if (titleNode == null || titleNode.isNull()) {
                return streams;
            }

            JsonNode playerNode = titleNode.get("player");
            if (playerNode == null || playerNode.isNull()) {
                return streams;
            }

            String host = playerNode.path("host").asText("cache.libria.fun");
            JsonNode listNode = playerNode.get("list");
            if (listNode == null || listNode.isNull()) {
                return streams;
            }

            // Обрабатываем как карту (когда ключи - номера серий "1", "2") или массив
            if (listNode.isObject()) {
                listNode.fields().forEachRemaining(entry -> {
                    JsonNode epNode = entry.getValue();
                    parseEpisodeNode(epNode, host, streams);
                });
            } else if (listNode.isArray()) {
                for (JsonNode epNode : listNode) {
                    if (epNode != null && !epNode.isNull()) {
                        parseEpisodeNode(epNode, host, streams);
                    }
                }
            }

        } catch (Exception e) {
            System.err.println("Ошибка получения потоков из AniLibria API: " + e.getMessage());
            e.printStackTrace();
        }
        return streams;
    }

    private void parseEpisodeNode(JsonNode epNode, String host, Map<Integer, String> streams) {
        int episodeNum = epNode.path("episode").asInt(-1);
        if (episodeNum == -1) {
            episodeNum = epNode.path("series").asInt(-1);
        }

        if (episodeNum != -1) {
            JsonNode hlsNode = epNode.get("hls");
            if (hlsNode != null && !hlsNode.isNull()) {
                // Выбираем лучшее доступное качество: FHD -> HD -> SD
                String relativeUrl = null;
                if (hlsNode.hasNonNull("fhd")) {
                    relativeUrl = hlsNode.get("fhd").asText();
                } else if (hlsNode.hasNonNull("hd")) {
                    relativeUrl = hlsNode.get("hd").asText();
                } else if (hlsNode.hasNonNull("sd")) {
                    relativeUrl = hlsNode.get("sd").asText();
                }

                if (relativeUrl != null && !relativeUrl.isEmpty()) {
                    String fullUrl = "https://" + host + relativeUrl;
                    streams.put(episodeNum, fullUrl);
                }
            }
        }
    }
}