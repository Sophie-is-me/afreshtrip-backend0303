package org.zou.web.service.impl;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.zou.allenum.RoleTypeEnum;
import org.zou.web.mapper.UsersMapper;
import org.zou.web.model.Users;
import org.zou.web.service.UserSyncService;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.Optional;

/**
 * User Synchronization Service
 * Manages the synchronization between Firebase users and the database
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserSyncServiceImpl implements UserSyncService {
    @Autowired
    private final UsersMapper usersMapper;

    /**
     * Find or create user from Firebase token
     *  按手机号查询用户信息，如果没有则新建用户信息并返回
     * @param decodedToken Firebase token with user information
     * @return Users containing user details
     */

    public Users findOrCreateUserByPhone(String phone){
        log.debug("Finding or creating user for phone: {}", phone);

        // 查看是否登记过
        Users existingUser = findUserByPhone(phone);

        if (existingUser != null) {
            // 存在返回
            log.debug("Found existing user for phone: {}", phone);
            return existingUser;
        }

        // Create new user with default role
        log.info("Creating new user for phone: {}", phone);
        try {
            return createNewUserFromPhone(phone);
        } catch (DuplicateKeyException e) {
            // Another thread created the user concurrently, fetch it again
            log.debug("Duplicate key exception caught, fetching existing user for phone: {}", phone);
            existingUser = findUserByPhone(phone);
            if (existingUser != null) {
                return existingUser;
            } else {
                log.error("Failed to create or find user for phone: {}", phone, e);
                throw new RuntimeException("Failed to create or find user", e);
            }
        }
    }

    /**
     * Find user by phone number
     */
    private Users findUserByPhone(String phone) {
        try {
            return usersMapper.selectOne(
                    new LambdaQueryWrapper<Users>()
                            .eq(Users::getPhone, phone)
                            .eq(Users::getIsDeleted, false)
            );
        } catch (Exception e) {
            log.error("Error finding user by phone: {}", phone, e);
            return null;
        }
    }

    /**
     * Create a new user from phone number
     */
    private Users createNewUserFromPhone(String phone) {
        // Create new user with default USER role
        Users newUser = new Users();
        newUser.setPhone(phone);
        newUser.setNickname("用户" + phone.substring(phone.length() - 4)); // Use last 4 digits as nickname
        newUser.setPassword(""); // SMS users don't have passwords
        newUser.setRole(RoleTypeEnum.ROLE_USER.getCode()); // Default role using enum
        newUser.setCreatedAt(OffsetDateTime.now());
//        newUser.setUpdatedAt(LocalDateTime.now());
        newUser.setIsDeleted(false);
        newUser.setIsActive(true);

        // Insert into database - DuplicateKeyException will be thrown if phone already exists
        usersMapper.insert(newUser);
        log.info("Successfully created new user with ID: {} for phone: {}", newUser.getId(), phone);
        return newUser;
    }


}