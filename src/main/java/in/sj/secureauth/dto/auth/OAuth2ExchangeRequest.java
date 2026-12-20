package in.sj.secureauth.dto.auth;

import jakarta.validation.constraints.NotBlank;

public class OAuth2ExchangeRequest {

    @NotBlank(message = "OAuth2 login code is required")
    private String code;

    public OAuth2ExchangeRequest() {
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }
}