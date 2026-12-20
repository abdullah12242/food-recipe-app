package com.abdullah.foodrecipeapp.service;

/** Sends a message to one user. The rest of the app only knows this interface. */
public interface NotificationService {

    /**
     * Sends a message to a user.
     *
     * @param userId  id of the user who should receive it
     * @param message the text, not blank
     * @return true if the message was handed over successfully
     */
    boolean send(int userId, String message);
}