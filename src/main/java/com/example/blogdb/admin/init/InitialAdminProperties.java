package com.example.blogdb.admin.init;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * application.properties의 app.initial-admin.* 설정값.
 */
@ConfigurationProperties(prefix = "app.initial-admin")
public record InitialAdminProperties(String username, String password) {
}
