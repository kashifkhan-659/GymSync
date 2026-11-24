package com.gymsync.bl.domain;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.HexFormat;

/**
 * Abstraction of a person who can log in. Subclasses override getRole() and canCheckIn()
 * (polymorphism, used by UC-12 scanId and the role home screens). BR-1: salted SHA-256 passwords.
 */
public abstract class User {

    protected int userId;
    protected String name;
    protected String email;
    protected String phone;
    protected String passwordHash;
    protected String photoPath;

    protected User(String name, String email, String phone, String password) {
        this.userId = Ids.next("users");
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.passwordHash = hashPassword(password);
    }

    // addition (§11.4): restore constructor, used only by stores
    protected User(int userId, String name, String email, String phone, String passwordHash, String photoPath) {
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.passwordHash = passwordHash;
        this.photoPath = photoPath;
    }

    // addition (§11.4): getters for display and persistence
    public int getUserId() {
        return userId;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getPhotoPath() {
        return photoPath;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public boolean checkPassword(String password) {
        if (passwordHash == null || password == null) {
            return false;
        }
        String salt = passwordHash.substring(0, passwordHash.indexOf(':') + 1);
        return passwordHash.equals(salt + sha256(salt + password));
    }

    /** Returns "salt:hash" with a fresh random salt. */
    protected String hashPassword(String password) {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        String saltText = HexFormat.of().formatHex(salt) + ":";
        return saltText + sha256(saltText + password);
    }

    private static String sha256(String text) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(text.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    public abstract String getRole();

    public abstract boolean canCheckIn();
}
