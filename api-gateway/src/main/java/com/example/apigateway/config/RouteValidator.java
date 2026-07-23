package com.example.apigateway.config;

import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.function.Predicate;

@Component
public class RouteValidator {

	public static final List<String> openApiEndpoints = List.of(
			"/api/v1/auth/login",
			"/api/v1/auth/register",
			"/api/v1/auth/refresh-token",
			"/eureka");

	public Predicate<ServerHttpRequest> isSecured = request -> openApiEndpoints
			.stream()
			.noneMatch(uri -> request.getURI().getPath().contains(uri));

	public boolean isAuthorized(String path, String method, List<String> roles) {
		for (RouteRule rule : AUTHORIZATION_RULES) {
			if (rule.matches(path, method)) {
				if (!rule.isAuthorized(roles)) {
					return false;
				}
			}
		}
		return true;
	}

	private static final List<RouteRule> AUTHORIZATION_RULES = List.of(
			// Toàn bộ phương thức truy cập vào /api/v1/categories/** đều yêu cầu ROLE_ADMIN
			new RouteRule("**/api/v1/categories/**", List.of(), List.of("ROLE_ADMIN"))
	);
}
