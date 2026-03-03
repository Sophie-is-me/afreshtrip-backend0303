package org.zou.web.service;

import org.zou.web.model.Users;

import java.util.Map;

public interface UserSyncService {
    public Users findOrCreateUserByPhone(String phone);
}
