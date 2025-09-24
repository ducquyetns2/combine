package com.ducquyet.combine.user;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;
    @GetMapping("/{userId}")
    ResponseEntity<User> getUserById(@PathVariable Integer userId) {
        return ResponseEntity.ok(userService.getUserById(userId));
    }
    @GetMapping
    ResponseEntity<UserRedis> getUserByUsername(@RequestParam("username") String username) {
        return ResponseEntity.ok(userService.getUserRedisByUsername(username));
    }
    @GetMapping("/criteria")
    ResponseEntity<User> getUserByUsernameUsingCriteria(@RequestParam("username") String username) {
        return ResponseEntity.ok(userService.getUserByUsernameUsingCriteria(username));
    }
}
