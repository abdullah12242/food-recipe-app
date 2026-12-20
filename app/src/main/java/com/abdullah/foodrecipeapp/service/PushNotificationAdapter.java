package com.abdullah.foodrecipeapp.service;

/** Adapter: makes the external push client usable as a NotificationService. */
public class PushNotificationAdapter implements NotificationService {

    private final ExternalPushClient client;

    /**
     * Creates the adapter.
     *
     * @param client the external push client, not null
     */
    public PushNotificationAdapter(ExternalPushClient client) {
        this.client = client;
    }

    /**
     * Returns the device token that belongs to a user.
     *
     * @param userId id of the user
     * @return the token
     */
    public static String deviceTokenFor(int userId) {
        throw new UnsupportedOperationException("not implemented yet");
    }

    @Override
    public boolean send(int userId, String message) {
        throw new UnsupportedOperationException("not implemented yet");
    }
}