package com.alura.literatura.service;

import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

@Service
public class ConsumoAPI {
    public String obtenerDatos(String url) {

            // Construyendo el Cliente (HttpClient)
            HttpClient client = HttpClient.newHttpClient();

            // Construyendo la Solicitud (HttpRequest)
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .build();

            // Construyendo la Respuesta (HttpResponse)
            HttpResponse<String> response = null;
            try {
                response = client.send(request, HttpResponse.BodyHandlers.ofString());
            } catch (IOException | InterruptedException e) {
                throw new RuntimeException("Error al conectar con la API de Gutendex: " + e.getMessage());
            }

            // Retornamos el cuerpo del JSON
            return response.body();
    }
}
