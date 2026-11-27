package com.fabric.air;

/** Immutable Home-profile data supplied by the current client or a future account service. */
public final class UserProfile {

    private final String displayName;
    private final String membershipLevel;
    private final String membershipExpiry;

    public UserProfile(String displayName, String membershipLevel, String membershipExpiry) {
        this.displayName = valueOrFallback(displayName, "Fabric User");
        this.membershipLevel = valueOrFallback(membershipLevel, "Member Lv. —");
        this.membershipExpiry = valueOrFallback(membershipExpiry, "Not synced");
    }

    public static UserProfile defaultProfile() {
        return new UserProfile("Fabric User", "Member Lv. —", "Not synced");
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getMembershipLevel() {
        return membershipLevel;
    }

    public String getMembershipExpiry() {
        return membershipExpiry;
    }

    private static String valueOrFallback(String value, String fallback) {
        return value == null || value.trim().isEmpty() ? fallback : value.trim();
    }
}
