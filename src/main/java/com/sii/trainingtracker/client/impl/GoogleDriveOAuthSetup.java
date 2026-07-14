package com.sii.trainingtracker.client.impl;

/**
 * One-time interactive setup: run this manually (not part of the app's normal startup) to
 * authorize the app against your personal Google account. Opens a browser consent screen,
 * then saves a reusable refresh token to {@code secrets/google-drive-tokens/}. Service
 * accounts cannot write to personal Drive storage (no quota of their own — see
 * https://developers.google.com/workspace/drive/api/guides/about-shareddrives), so this app
 * uploads as the authorizing user instead.
 *
 * Usage:
 *   mvn exec:java -Dexec.mainClass=com.sii.trainingtracker.client.impl.GoogleDriveOAuthSetup
 */
public final class GoogleDriveOAuthSetup {

    private GoogleDriveOAuthSetup() {
    }

    public static void main(String[] args) throws Exception {
        String clientSecretPath = args.length > 0 ? args[0] : "secrets/google-oauth-client.json";
        String tokenStoreDir = args.length > 1 ? args[1] : "secrets/google-drive-tokens";

        System.out.println("Opening browser for Google Drive authorization...");
        GoogleDriveOAuth.authorizeInteractively(clientSecretPath, tokenStoreDir);
        System.out.println("Authorization complete. Refresh token saved to: " + tokenStoreDir);
        System.out.println("You can now start the backend normally — Drive uploads will use this account.");
    }
}
