package com.fixflow.identity.service;

import com.fixflow.identity.dto.request.LoginRequest;
import com.fixflow.identity.dto.response.LoginResponse;

public interface AuthService {

    LoginResponse login(LoginRequest request);
}
