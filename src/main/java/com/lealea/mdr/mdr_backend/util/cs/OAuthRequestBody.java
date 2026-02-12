package com.lealea.mdr.mdr_backend.util.cs;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class OAuthRequestBody {

    @JsonProperty("grant_type")
    private String grantType;

    @JsonProperty("client_id")
    private String clientId;

    @JsonProperty("client_secret")
    private String clientSecret;

    @JsonProperty("username")
    private String username;

    @JsonProperty("password")
    private String password;

    @JsonProperty("scope")
    private String scope;

    @JsonProperty("refresh_token")
    private String refreshToken;
    
}
