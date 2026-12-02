package com.terratrack.model;
/**
 * Stores the account ID, login name, and stored password hash for a TerraTrack user.
 */
public record User(String userId, String username, String passwordHash) {
}
