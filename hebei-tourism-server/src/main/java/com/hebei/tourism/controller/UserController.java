package com.hebei.tourism.controller;

import com.hebei.tourism.common.PageResult;
import com.hebei.tourism.common.Result;
import com.hebei.tourism.entity.User;
import com.hebei.tourism.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> params) {
        return userService.login(params.get("username"), params.get("password"));
    }

    @PostMapping("/register")
    public Result<String> register(@RequestBody User user) {
        return userService.register(user);
    }

    @GetMapping("/info")
    public Result<User> getInfo(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return userService.getInfo(userId);
    }

    @PutMapping("/update")
    public Result<String> updateInfo(@RequestBody User user, HttpServletRequest request) {
        user.setId((Long) request.getAttribute("userId"));
        return userService.updateInfo(user);
    }

    @PutMapping("/password")
    public Result<String> changePassword(@RequestBody Map<String, String> params, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return userService.changePassword(userId, params.get("oldPassword"), params.get("newPassword"));
    }

    @PostMapping("/resetPassword")
    public Result<String> resetPassword(@RequestBody Map<String, String> params) {
        return userService.resetPassword(params.get("username"), params.get("phone"), params.get("newPassword"));
    }

    @GetMapping("/list")
    public Result<PageResult<User>> listUsers(@RequestParam(required = false) String role,
                                               @RequestParam(required = false) Integer status,
                                               @RequestParam(required = false) String keyword,
                                               @RequestParam(defaultValue = "1") int pageNum,
                                               @RequestParam(defaultValue = "10") int pageSize) {
        return Result.success(userService.listUsers(role, status, keyword, pageNum, pageSize));
    }

    @PutMapping("/status/{id}")
    public Result<String> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        return userService.updateUserStatus(id, status);
    }

    @PostMapping("/manage/add")
    public Result<String> adminAdd(@RequestBody User user, HttpServletRequest request) {
        Long operatorId = (Long) request.getAttribute("userId");
        return userService.adminAddUser(user, operatorId);
    }

    @PutMapping("/manage/update")
    public Result<String> adminUpdate(@RequestBody User user, HttpServletRequest request) {
        Long operatorId = (Long) request.getAttribute("userId");
        return userService.adminUpdateUser(user, operatorId);
    }

    @DeleteMapping("/manage/delete/{id}")
    public Result<String> adminDelete(@PathVariable Long id, HttpServletRequest request) {
        Long operatorId = (Long) request.getAttribute("userId");
        return userService.adminDeleteUser(id, operatorId);
    }
}
