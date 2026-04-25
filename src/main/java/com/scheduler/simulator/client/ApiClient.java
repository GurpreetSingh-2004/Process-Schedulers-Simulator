package com.scheduler.simulator.client;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.scheduler.simulator.model.SimulationRequest;
import com.scheduler.simulator.model.SimulationResult;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

import javax.swing.JOptionPane;
import java.io.IOException;
import java.util.List;
import java.util.Map;

public class ApiClient {
    private static final MediaType JSON = MediaType.parse("application/json; charset=utf-8");

    private final OkHttpClient httpClient;
    private final ObjectMapper objectMapper;
    private final String baseUrl;

    public ApiClient() {
        this("http://127.0.0.1:5000");
    }

    public ApiClient(String baseUrl) {
        this.baseUrl = baseUrl;
        this.httpClient = new OkHttpClient();
        this.objectMapper = new ObjectMapper();
    }

    /**
     * Fetches supported algorithm identifiers from backend.
     *
     * @return list of algorithm names
     */
    public List<String> fetchAlgorithms() {
        Request request = new Request.Builder()
                .url(baseUrl + "/algorithms")
                .get()
                .build();

        try (Response response = httpClient.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                String message = extractErrorMessage(response);
                showError(message);
                throw new RuntimeException("Failed to fetch algorithms: " + message);
            }
            String body = response.body() == null ? "{}" : response.body().string();
            Map<String, List<String>> payload = objectMapper.readValue(body, new TypeReference<>() {
            });
            return payload.getOrDefault("algorithms", List.of());
        } catch (IOException ex) {
            String message = "Failed to fetch algorithms: " + ex.getMessage();
            showError(message);
            throw new RuntimeException(message, ex);
        }
    }

    /**
     * Sends simulation request and returns deserialized result.
     *
     * @param simulationRequest request payload
     * @return simulation result
     */
    public SimulationResult sendSimulationRequest(SimulationRequest simulationRequest) {
        try {
            String json = objectMapper.writeValueAsString(simulationRequest);
            RequestBody body = RequestBody.create(json, JSON);
            Request request = new Request.Builder()
                    .url(baseUrl + "/simulate")
                    .post(body)
                    .build();

            try (Response response = httpClient.newCall(request).execute()) {
                if (!response.isSuccessful()) {
                    String message = extractErrorMessage(response);
                    showError(message);
                    throw new RuntimeException("Simulation request failed: " + message);
                }
                String responseBody = response.body() == null ? "{}" : response.body().string();
                return objectMapper.readValue(responseBody, SimulationResult.class);
            }
        } catch (IOException ex) {
            String message = "Simulation request failed: " + ex.getMessage();
            showError(message);
            throw new RuntimeException(message, ex);
        }
    }

    private String extractErrorMessage(Response response) throws IOException {
        String responseBody = response.body() == null ? "" : response.body().string();
        if (responseBody.isBlank()) {
            return "HTTP " + response.code() + " with empty response";
        }
        try {
            Map<String, Object> payload = objectMapper.readValue(responseBody, new TypeReference<>() {
            });
            Object error = payload.get("error");
            if (error != null) {
                return String.valueOf(error);
            }
        } catch (Exception ignored) {
            return "HTTP " + response.code() + ": " + responseBody;
        }
        return "HTTP " + response.code() + ": " + responseBody;
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(null, message, "API Error", JOptionPane.ERROR_MESSAGE);
    }
}
