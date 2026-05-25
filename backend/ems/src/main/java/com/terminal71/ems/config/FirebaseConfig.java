package com.terminal71.ems.config;

import java.io.InputStream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.database.FirebaseDatabase;

import jakarta.annotation.PostConstruct;

@Configuration
public class FirebaseConfig {

    private static final Logger log = LoggerFactory.getLogger(FirebaseConfig.class);

    @PostConstruct
    public void initialize() {
        try {
            ClassPathResource res = new ClassPathResource("terminal71-ems-firebase-adminsdk-fbsvc-284681596a.json");
            if (!res.exists()) {
                log.warn("Firebase service account not found on classpath; skipping Firebase initialization");
                return;
            }

            try (InputStream serviceAccount = res.getInputStream()) {
                FirebaseOptions options = FirebaseOptions.builder()
                        .setCredentials(GoogleCredentials.fromStream(serviceAccount))
                        .setDatabaseUrl("https://terminal71-ems.firebaseio.com")
                        .build();

                if (FirebaseApp.getApps().isEmpty()) {
                    FirebaseApp.initializeApp(options);
                    log.info("Firebase initialized from classpath service account with Realtime Database");
                }
            }

        } catch (Exception e) {
            log.warn("Failed to initialize Firebase SDK, continuing without it", e);
        }
    }

    @org.springframework.context.annotation.Bean
    public FirebaseDatabase firebaseDatabase() {
        return FirebaseDatabase.getInstance();
    }
}
