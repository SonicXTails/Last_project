package com.example.last_project.service;

import com.example.last_project.dto.JwtResponse;
import com.example.last_project.dto.LoginRequest;
import com.example.last_project.model.Book;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Service
public class BookApiClient {

    private final RestTemplate restTemplate;
    private final String baseUrl;

    private final String clientUsername;
    private final String clientPassword;

    private String jwtToken;

    public BookApiClient(RestTemplate restTemplate,
                         @Value("${api.base-url:http://localhost:8080}") String baseUrl,
                         @Value("${api.client.username:administrator}") String clientUsername,
                         @Value("${api.client.password:werawera00}") String clientPassword) {
        this.restTemplate = restTemplate;
        this.baseUrl = baseUrl;
        this.clientUsername = clientUsername;
        this.clientPassword = clientPassword;
    }

    public List<Book> getAllBooks() {
        ResponseEntity<Book[]> response =
                restTemplate.getForEntity(baseUrl + "/api/books", Book[].class);
        Book[] body = response.getBody();
        if (body == null) {
            return Collections.emptyList();
        }
        return Arrays.asList(body);
    }

    public Book getBook(Long id) {
        ResponseEntity<Book> response =
                restTemplate.getForEntity(baseUrl + "/api/books/" + id, Book.class);
        return response.getBody();
    }

    public Book createBook(Book book) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(getJwtToken());
        HttpEntity<Book> entity = new HttpEntity<Book>(book, headers);

        ResponseEntity<Book> response =
                restTemplate.postForEntity(baseUrl + "/api/books", entity, Book.class);
        return response.getBody();
    }

    public Book updateBook(Long id, Book book) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(getJwtToken());
        HttpEntity<Book> entity = new HttpEntity<Book>(book, headers);

        ResponseEntity<Book> response =
                restTemplate.exchange(baseUrl + "/api/books/" + id,
                        HttpMethod.PUT,
                        entity,
                        Book.class);
        return response.getBody();
    }

    public void deleteBook(Long id) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(getJwtToken());
        HttpEntity<Void> entity = new HttpEntity<Void>(headers);

        restTemplate.exchange(baseUrl + "/api/books/" + id,
                HttpMethod.DELETE,
                entity,
                Void.class);
    }

    public void softDeleteBook(Long id) {
        Book book = getBook(id);
        if (book != null) {
            book.setDeleted(true);
            updateBook(id, book);
        }
    }

    public void deleteMany(List<Long> ids) {
        for (Long id : ids) {
            deleteBook(id);
        }
    }

    public void softDeleteMany(List<Long> ids) {
        for (Long id : ids) {
            softDeleteBook(id);
        }
    }

    private String getJwtToken() {
        if (jwtToken == null) {
            LoginRequest request = new LoginRequest();
            request.setUsername(clientUsername);
            request.setPassword(clientPassword);

            ResponseEntity<JwtResponse> response =
                    restTemplate.postForEntity(
                            baseUrl + "/api/auth/login",
                            request,
                            JwtResponse.class
                    );
            JwtResponse body = response.getBody();
            if (body != null) {
                jwtToken = body.getToken();
            }
        }
        return jwtToken;
    }
}