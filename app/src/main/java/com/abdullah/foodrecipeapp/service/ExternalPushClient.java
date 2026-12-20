package com.abdullah.foodrecipeapp.service;

/** Stands for the external push service, which has its own incompatible interface. */
public interface ExternalPushClient {

    /** Status code: message accepted. */
    int OK = 200;
    /** Status code: the request was invalid. */
    int BAD_REQUEST = 400;
    /** Status code: the service failed. */
    int SERVER_ERROR = 500;

    /**
     * Pushes a message to a device.
     *
     * @param deviceToken token that identifies the device
     * @param title       title of the notification
     * @param body        text of the notification
     * @return a status code, OK on success
     */
    int pushToDevice(String deviceToken, String title, String body);
}
