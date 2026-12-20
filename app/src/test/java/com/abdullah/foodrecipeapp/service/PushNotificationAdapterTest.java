package com.abdullah.foodrecipeapp.service;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;

public class PushNotificationAdapterTest {

    /** Fake external service that records what it receives. */
    private static class RecordingClient implements ExternalPushClient {
        private int calls;
        private String token;
        private String title;
        private String body;
        private int statusToReturn = ExternalPushClient.OK;
        private RuntimeException failure;

        @Override
        public int pushToDevice(String deviceToken, String title, String body) {
            calls++;
            this.token = deviceToken;
            this.title = title;
            this.body = body;
            if (failure != null) {
                throw failure;
            }
            return statusToReturn;
        }
    }

    private RecordingClient client;
    private PushNotificationAdapter adapter;

    @Before
    public void setUp() {
        client = new RecordingClient();
        adapter = new PushNotificationAdapter(client);
    }

    @Test
    public void constructor_nullClient_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> new PushNotificationAdapter(null));
    }

    @Test
    public void send_validMessage_returnsTrue() {
        assertTrue(adapter.send(5, "Your recipe was approved"));
    }

    @Test
    public void send_validMessage_passesTokenTitleAndBodyToClient() {
        adapter.send(5, "Your recipe was approved");
        assertEquals(1, client.calls);
        assertEquals("device-5", client.token);
        assertEquals("Your recipe was approved", client.body);
        assertFalse(client.title.isEmpty());
    }

    @Test
    public void send_clientReturnsErrorCode_returnsFalse() {
        client.statusToReturn = ExternalPushClient.SERVER_ERROR;
        assertFalse(adapter.send(5, "Hello"));
    }

    @Test
    public void send_clientThrowsException_returnsFalseInsteadOfCrashing() {
        client.failure = new IllegalStateException("network down");
        assertFalse(adapter.send(5, "Hello"));
    }

    @Test
    public void send_blankMessage_throwsExceptionAndDoesNotCallClient() {
        assertThrows(IllegalArgumentException.class, () -> adapter.send(5, "  "));
        assertEquals(0, client.calls);
    }

    @Test
    public void send_nullMessage_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> adapter.send(5, null));
    }

    @Test
    public void send_userIdZero_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> adapter.send(0, "Hello"));
    }

    @Test
    public void send_userIdOne_isAccepted() {
        assertTrue(adapter.send(1, "Hello"));
    }

    @Test
    public void deviceTokenFor_userId_returnsDeviceToken() {
        assertEquals("device-42", PushNotificationAdapter.deviceTokenFor(42));
    }
}