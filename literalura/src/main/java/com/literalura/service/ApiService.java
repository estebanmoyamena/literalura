package com.literalura.service;

import com.literalura.dto.AuthorDTO;
import com.literalura.dto.BookDTO;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Service;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

@Service
public class ApiService {
    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final ObjectMapper objectMapper = new ObjectMapper();

    public BookDTO getBookData(String title) throws Exception {
        String url = "https://gutendex.com/books/?search=" + title.replace(" ", "%20");
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new RuntimeException("Error al conectar con la API: " + response.statusCode());
        }

        JsonNode rootNode = objectMapper.readTree(response.body());
        JsonNode results = rootNode.path("results");

        if (results.isEmpty()) {
            return null;
        }

        JsonNode firstBook = results.get(0);
        BookDTO bookDTO = objectMapper.treeToValue(firstBook, BookDTO.class);

        // Simplificar a un solo autor y un solo idioma
        if (bookDTO != null && !bookDTO.authors().isEmpty()) {
            List<AuthorDTO> authors = List.of(bookDTO.authors().get(0));
            List<String> languages = !bookDTO.languages().isEmpty() ?
                    List.of(bookDTO.languages().get(0)) : List.of("en");

            return new BookDTO(
                    bookDTO.title(),
                    authors,
                    languages,
                    bookDTO.downloadCount()
            );
        }

        return bookDTO;
    }
}