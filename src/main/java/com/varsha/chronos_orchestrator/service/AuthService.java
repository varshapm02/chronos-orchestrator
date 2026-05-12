package com.varsha.chronos_orchestrator.service;

import com.varsha.chronos_orchestrator.dto.request.LoginRequest;
import com.varsha.chronos_orchestrator.dto.request.RegisterRequest;
import com.varsha.chronos_orchestrator.dto.response.AuthResponse;

public interface AuthService {

    AuthResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);
}
