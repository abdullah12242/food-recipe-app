package com.abdullah.foodrecipeapp.service;

import java.util.logging.Level;
import java.util.logging.Logger;

/** Adapter: makes the external push client usable as a NotificationService. */
public class PushNotificationAdapter implements NotificationService {

    private static final Logger LOGGER =
            Logger.getLogger(PushNotificationAdapter.class.getName());
    private static final String TITLE = "Food Recipe App";

    private final ExternalPushClient client;

    /**
     * Creates the adapter.
     *
     * @param client the external push client, not null
     */
    public PushNotificationAdapter(ExternalPushClient client) {
        if (client == null) {
            throw new IllegalArgumentException("Push client must not be null");
        }
        this.client = client;
    }

    /**
     * Returns the device token that belongs to a user.
     *
     * @param userId id of the user
     * @return the token
     */
    public static String deviceTokenFor(int userId) {
        return "device-" + userId;
    }

    /**
     * Sends a message by translating our call into the external service's call.
     * A failing service never crashes the app: the problem is logged and false is returned.
     *
     * @param userId  id of the receiver, greater than 0
     * @param message the text, not blank
     * @return true if the external service accepted the message
     */
    @Override
    public boolean send(int userId, String message) {
        // preconditions
        if (userId <= 0) {
            throw new IllegalArgumentException("User id must be greater than 0");
        }
        if (message == null || message.trim().isEmpty()) {
            throw new IllegalArgumentException("Message must not be empty");
        }
        try {
            int status = client.pushToDevice(deviceTokenFor(userId), TITLE, message);
            if (status == ExternalPushClient.OK) {
                LOGGER.log(Level.INFO, "Notification sent to user {0}", userId);
                return true;
            }
            LOGGER.log(Level.WARNING, "Push service answered with status {0}", status);
            return false;
        } catch (RuntimeException e) {
            LOGGER.log(Level.WARNING, "Push service failed for user " + userId, e);
            return false;
        }
    }
}