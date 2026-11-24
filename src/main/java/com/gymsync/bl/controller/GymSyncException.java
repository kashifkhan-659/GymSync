package com.gymsync.bl.controller;

/**
 * addition (§11.1): a "break" frame of a sequence diagram. The message is shown to the user as is.
 */
public class GymSyncException extends RuntimeException {

    public GymSyncException(String message) {
        super(message);
    }
}
