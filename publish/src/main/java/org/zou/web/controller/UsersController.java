package org.zou.web.controller;


import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.zou.dto.UserDto;
import org.zou.dto.UsersDto;
import org.zou.publish.domain.AjaxResult;
import org.zou.util.JwtUtil;
import org.zou.web.service.IUsersService;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UsersController {
    @Autowired
    private IUsersService userService;

    private final JwtUtil jwtUtil;

    @PostMapping("/profile")
    public AjaxResult updateProfile(@RequestBody @Validated UsersDto usersDto,  HttpServletRequest request) {
        UserDto user = jwtUtil.getUser(request);
        Long userId = user.getId();
        usersDto.setUserId(userId);
        boolean updated = userService.updateProfile(usersDto);
        return   AjaxResult.success(updated,"修改成功");
    }

//    @GetMapping("/profile")
//    @Operation(
//            summary = "Get user profile",
//            description = "Retrieves the current user's profile information. Requires Firebase authentication.",
//            security = @SecurityRequirement(name = "firebase-auth")
//    )
//    public Result<UserProfileDto> getProfile() {
//        Long userId = UserContextUtil.getCurrentUserId();
//        Users user = userService.getById(userId);
//        if (user == null) {
//            return Result.error("User not found");
//        }
//        UserProfileDto profile = new UserProfileDto();
//        profile.setUserId(user.getUserId());
//        profile.setNickname(user.getNickname());
//        profile.setGender(user.getGender());
//        profile.setBirthDate(user.getBirthDate());
//        profile.setPhone(user.getPhone());
//        profile.setEmail(user.getEmail());
//        profile.setImageUrl(user.getImageUrl());
//        return Result.success(profile);
//    }
//
    @GetMapping("/features")
    public AjaxResult  getUserFeatures(  HttpServletRequest request) {
        UserDto user = jwtUtil.getUser(request);
        Long userId = user.getId();
        return AjaxResult.success(userService.getUserFeatures(userId),"用户信息查询");
    }

}

