package com.lealea.mdr.mdr_backend.util.cs;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class OAuthResponseBody {
    
    @JsonProperty("access_token")
    private String accessToken;

    @JsonProperty("expires_in")
    private Long expiresIn;

    @JsonProperty("token_type")
    private String tokenType;

    @JsonProperty("scope")
    private String scope;

}
