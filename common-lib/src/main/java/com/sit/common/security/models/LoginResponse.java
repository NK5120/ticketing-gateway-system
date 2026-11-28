package com.sit.common.security.models;

import java.util.List;

public record LoginResponse(String token, String type, String username, List<String> roles) {

}
