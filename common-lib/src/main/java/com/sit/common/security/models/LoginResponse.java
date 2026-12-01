package com.sit.common.security.models;

import java.util.List;

public record LoginResponse(String accessToken, String refreshToken, String type, String username, List<String> roles) {

}
