package com.fabric.air;

/**
 * Boundary for a future account backend. The provider owns transport and must return on the UI
 * thread; Home only receives a ready-to-render {@link UserProfile}.
 */
public interface UserProfileProvider {

    void requestProfile(Callback callback);

    interface Callback {
        void onProfileReceived(UserProfile profile);
    }
}
