package com.kakiang.StockWeb.security.domain;

import java.util.List;

public record LoginResponse(String token, String username, List<String> roles) {
}
