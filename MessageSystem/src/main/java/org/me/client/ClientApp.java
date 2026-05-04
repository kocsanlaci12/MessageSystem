package org.me.client;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class ClientApp {
    private final HttpClient httpClient = HttpClient.newBuilder()
            .version(HttpClient.Version.HTTP_1_1)
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    public void sendTask(String type, String data, String version) throws Exception {
        String safeData = data.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "")
                .replace("\r", "")
                .replace("\t", "");

        String json = String.format(
                "{\"version\":\"%s\", \"fileType\":\"%s\", \"content\":\"%s\"}",
                version, type, safeData
        );

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:8080/MessageSystem/api/messages"))
                .header("Content-Type", "application/json")
                .timeout(Duration.ofSeconds(20))
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 200) {
            System.out.println("[KLIENS] Siker! Szerver valasza: " + response.body());
        } else {
            System.err.println("[KLIENS] Hiba! Státuszkód: " + response.statusCode());
            System.err.println("Küldött JSON eleje: " + (json.length() > 100 ? json.substring(0, 100) : json));
            System.err.println("Szerver hibaüzenete: " + response.body());
        }
    }
}