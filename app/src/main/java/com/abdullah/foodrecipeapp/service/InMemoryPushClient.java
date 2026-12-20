package com.abdullah.foodrecipeapp.service;

import java.util.List;

/** Simple push client that keeps the messages inside the app, so users can read them. */
public class InMemoryPushClient implements ExternalPushClient {

    @Override
    public int pushToDevice(String deviceToken, String title, String body) {
        throw new UnsupportedOperationException("not implemented yet");
    }

    /**
     * Returns the messages received by a device.
     *
     * @param deviceToken the device token
     * @return a copy of the messages, oldest first
     */
    public List<String> getMessages(String deviceToken) {
        throw new UnsupportedOperationException("not implemented yet");
    }
}