package com.sii.trainingtracker.client.impl;

import com.google.api.client.auth.oauth2.Credential;
import com.google.api.client.extensions.java6.auth.oauth2.AuthorizationCodeInstalledApp;
import com.google.api.client.extensions.jetty.auth.oauth2.LocalServerReceiver;
import com.google.api.client.googleapis.auth.oauth2.GoogleAuthorizationCodeFlow;
import com.google.api.client.googleapis.auth.oauth2.GoogleClientSecrets;
import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.client.util.store.FileDataStoreFactory;

import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.nio.file.Path;
import java.util.List;

/** Shared OAuth setup for authorizing this app against a real Google account's Drive
 * (service accounts can't write to personal Drive storage — see GoogleDriveOAuthSetup). */
final class GoogleDriveOAuth {

    static final List<String> SCOPES = List.of("https://www.googleapis.com/auth/drive.file");

    private GoogleDriveOAuth() {
    }

    static Credential loadCredential(String clientSecretPath, String tokenStoreDir) throws Exception {
        GoogleClientSecrets clientSecrets;
        try (InputStreamReader reader = new InputStreamReader(new FileInputStream(clientSecretPath))) {
            clientSecrets = GoogleClientSecrets.load(GsonFactory.getDefaultInstance(), reader);
        }

        GoogleAuthorizationCodeFlow flow = new GoogleAuthorizationCodeFlow.Builder(
                GoogleNetHttpTransport.newTrustedTransport(),
                GsonFactory.getDefaultInstance(),
                clientSecrets,
                SCOPES
        ).setDataStoreFactory(new FileDataStoreFactory(Path.of(tokenStoreDir).toFile()))
                .setAccessType("offline")
                .build();

        return flow.loadCredential("user");
    }

    /** Runs the interactive browser consent flow and persists the resulting refresh token
     * to the token store. Only needs to run once (or again if access is revoked). */
    static Credential authorizeInteractively(String clientSecretPath, String tokenStoreDir) throws Exception {
        GoogleClientSecrets clientSecrets;
        try (InputStreamReader reader = new InputStreamReader(new FileInputStream(clientSecretPath))) {
            clientSecrets = GoogleClientSecrets.load(GsonFactory.getDefaultInstance(), reader);
        }

        GoogleAuthorizationCodeFlow flow = new GoogleAuthorizationCodeFlow.Builder(
                GoogleNetHttpTransport.newTrustedTransport(),
                GsonFactory.getDefaultInstance(),
                clientSecrets,
                SCOPES
        ).setDataStoreFactory(new FileDataStoreFactory(Path.of(tokenStoreDir).toFile()))
                .setAccessType("offline")
                .build();

        LocalServerReceiver receiver = new LocalServerReceiver.Builder().setPort(8089).build();
        return new AuthorizationCodeInstalledApp(flow, receiver).authorize("user");
    }
}
