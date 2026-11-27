package com.cookie.base;

/** Immutable account data rendered by the Board page. */
public final class AccountSnapshot {
    public final String userId;
    public final String membership;
    public final String expiresOn;
    public final String statusMessage;

    public AccountSnapshot(String userId, String membership, String expiresOn, String statusMessage) {
        this.userId = requireValue(userId);
        this.membership = requireValue(membership);
        this.expiresOn = requireValue(expiresOn);
        this.statusMessage = requireValue(statusMessage);
    }

    /**
     * The overlay has no account provider yet. Keep the empty state explicit
     * instead of presenting invented membership or expiry details as real.
     */
    public static AccountSnapshot unavailable() {
        return new AccountSnapshot(
                "Not linked",
                "Unavailable",
                "—",
                "Link an account to view membership and expiry details."
        );
    }

    private static String requireValue(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("Account values must not be empty");
        }
        return value;
    }
}
