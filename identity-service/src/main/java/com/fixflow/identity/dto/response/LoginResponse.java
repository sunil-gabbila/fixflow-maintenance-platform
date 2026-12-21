package com.fixflow.identity.dto.response;

import com.fixflow.identity.constant.SecurityConstants;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoginResponse {

    private String accessToken;

    @Builder.Default
    private String tokenType = SecurityConstants.BEARER;

    private Long expiresIn;

    private UserResponse user;
}
