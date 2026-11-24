package com.gymsync.bl.service;

import com.gymsync.bl.domain.User;

/**
 * The external Notification Service as controllers see it (Indirection, Protected Variations).
 * UC-01, UC-06 to UC-10.
 */
public interface INotificationService {

    /** True when delivered now; false when it failed and will be retried later. */
    boolean notify(User user, String message);
}
