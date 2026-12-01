package model.bean;

import java.math.BigInteger;

public final class AuthenticatedUser {

    private final BigInteger id;
    private final String username;
    private final String fullName;
    private final String role;

    public AuthenticatedUser(BigInteger id, String username, String fullName, String role) {
        this.id = id;
        this.username = username;
        this.fullName = fullName;
        this.role = role;
    }

    public BigInteger getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getFullName() {
        return fullName;
    }

    public String getRole() {
        return role;
    }
}
