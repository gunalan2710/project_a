package com.typebot.controller;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class GoogleAuthController {

    @GetMapping("/auth/google")
    public Map<String, Object> getGoogleUser(@AuthenticationPrincipal OAuth2User user) {
        if (user == null) {
            return Map.of("error", "User not authenticated");
        }
        return user.getAttributes();
    }
}
