package com.abdullah.foodrecipeapp.service;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.List;
import org.junit.Before;
import org.junit.Test;

public class InMemoryPushClientTest {

    private InMemoryPushClient client;

    @Before
    public void setUp() {
        client = new InMemoryPushClient();
    }

    @Test
    public void pushToDevice_validData_returnsOkAndStoresBody() {
        assertEquals(ExternalPushClient.OK, client.pushToDevice("device-1", "Title", "Hello"));
        assertEquals("Hello", client.getMessages("device-1").get(0));
    }

    @Test
    public void pushToDevice_twoMessages_keepsOrder() {
        client.pushToDevice("device-1", "Title", "First");
        client.pushToDevice("device-1", "Title", "Second");
        List<String> messages = client.getMessages("device-1");
        assertEquals(2, messages.size());
        assertEquals("First", messages.get(0));
        assertEquals("Second", messages.get(1));
    }

    @Test
    public void pushToDevice_emptyToken_returnsBadRequest() {
        assertEquals(ExternalPushClient.BAD_REQUEST, client.pushToDevice("", "Title", "Hello"));
    }

    @Test
    public void pushToDevice_nullBody_returnsBadRequest() {
        assertEquals(ExternalPushClient.BAD_REQUEST, client.pushToDevice("device-1", "Title", null));
    }

    @Test
    public void getMessages_unknownToken_returnsEmptyList() {
        assertTrue(client.getMessages("device-99").isEmpty());
    }

    @Test
    public void getMessages_changingReturnedList_doesNotAffectInbox() {
        client.pushToDevice("device-1", "Title", "Hello");
        client.getMessages("device-1").clear();
        assertEquals(1, client.getMessages("device-1").size());
    }
}