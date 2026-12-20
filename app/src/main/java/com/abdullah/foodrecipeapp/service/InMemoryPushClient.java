package com.abdullah.foodrecipeapp.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/** Simple push client that keeps the messages inside the app, so users can read them. */
public class InMemoryPushClient implements ExternalPushClient {

    private final Map<String, List<String>> inbox = new ConcurrentHashMap<>();

    @Override
    public int pushToDevice(String deviceToken, String title, String body) {
        if (deviceToken == null || deviceToken.isEmpty() || body == null) {
            return BAD_REQUEST;
        }
        inbox.computeIfAbsent(deviceToken, k -> new CopyOnWriteArrayList<>()).add(body);
        return OK;
    }

    /**
     * Returns the messages received by a device.
     *
     * @param deviceToken the device token
     * @return a copy of the messages, oldest first
     */
    public List<String> getMessages(String deviceToken) {
        List<String> messages = inbox.get(deviceToken);
        return messages == null ? new ArrayList<>() : new ArrayList<>(messages);
    }
}