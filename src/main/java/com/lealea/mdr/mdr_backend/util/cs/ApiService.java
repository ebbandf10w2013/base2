package com.lealea.mdr.mdr_backend.util.cs;
import java.net.URI;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.util.UriComponentsBuilder;

import com.lealea.mdr.mdr_backend.exception.MyResponseException;

import reactor.core.publisher.Mono;

@Service
public class ApiService {

    @Autowired
    private WebClient webClient;
    @Autowired
    private RestClient restClient;



    // API呼叫寫法一
    // 成功回傳 200
    public Mono<ResponseEntity<OAuthResponseBody>> postOauth(@NonNull String baseUrl, OAuthRequestBody request) {


        try {
            String grantType = request.getGrantType();
            if (grantType == null) {
                grantType = "client_credentials";
            }

            BodyInserters.FormInserter<String> inserter = BodyInserters
                    .fromFormData("grant_type", grantType);
            String clientId = request.getClientId();
            if (clientId != null) {
                inserter = inserter.with("client_id", clientId);
            }
            String clientSecret = request.getClientSecret();
            if (clientSecret != null) {
                inserter = inserter.with("client_secret", clientSecret);
            }
            String username = request.getUsername();
            if (username != null) {
                inserter = inserter.with("username", username);
            }
            String password = request.getPassword();
            if (password != null) {
                inserter = inserter.with("password", password);
            }
            String scope = request.getScope();
            if (scope != null) {
                inserter = inserter.with("scope", scope);
            }

            return webClient.post()
                    .uri(baseUrl)
                    .contentType(Objects.requireNonNull(MediaType.APPLICATION_FORM_URLENCODED))
                    .body(inserter)
                .retrieve()
                .toEntity(OAuthResponseBody.class);
        } catch (Exception e) {
            e.printStackTrace();
            return Mono.error(e);
        }
    }
    public ResponseEntity<OAuthResponseBody> postOauth2(@NonNull String baseUrl, OAuthRequestBody request) {
        try {
            URI fullUrl = UriComponentsBuilder.fromUriString(baseUrl )
                    .queryParam("client_id", request.getClientId())
                    .queryParam("client_secret", request.getClientSecret())
                    .build().toUri();
            return restClient.post()
                    .uri(fullUrl)
                    .contentType(Objects.requireNonNull(MediaType.APPLICATION_FORM_URLENCODED))
                .retrieve()
                .toEntity(OAuthResponseBody.class);
        } catch (Exception e) {
            e.printStackTrace();
            throw new MyResponseException(HttpStatus.INTERNAL_SERVER_ERROR, "OAuth 伺服器錯誤");
        }
    }

}
