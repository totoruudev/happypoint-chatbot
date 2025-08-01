package com.happypoint.app.controller;

import com.happypoint.app.dto.LoginRequestDto;
import com.happypoint.app.dto.SignupRequestDto;
import com.happypoint.app.entity.User;
import com.happypoint.app.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("api/user")
@CrossOrigin(origins = "*")
public class UserRestController {

    public final UserService userService;

    // 회원가입 페이지
    @PostMapping("/join")
    public User joinUser(@RequestBody SignupRequestDto signupRequestDto) {
        return userService.join(signupRequestDto);
    }

    @PostMapping("/login")
    public boolean login(@RequestBody LoginRequestDto loginRequestDto) {
        User user = userService.login(loginRequestDto);
        boolean ps = false;
        if (user != null) {
            ps = true;
        }
        return ps;
    }

    @GetMapping("/detail/{no}")
    public User getUserByNo(@PathVariable("no") Long no) {
        return userService.getUserByNo(no);
    }

    // ID로 회원 조회
    @GetMapping("/id/{id}")
    public User getUserById(@PathVariable("id") String id) {
        return userService.getUserById(id);
    }

    // 회원 목록 조회
    @GetMapping("/list")
    public List<User> getAllUsers() {
        return userService.getUserList();
    }

    // 업데이트 된 회원 정보를 DB로 전송
    @PutMapping("/update")
    public User updateUser(@RequestBody User user) {
        return userService.update(user);
    }

    // 회원 번호로 회원을 조회하고 해당 회원 삭제
    @DeleteMapping("/delete/{no}")
    public void deleteUser(@PathVariable("no") Long no) {
        userService.delete(no);
    }

    // ID 중복 조회
    @GetMapping("/checkId")
    public boolean checkDuplicateId(@RequestParam("id") String id) {
        return userService.idCheck(id);
    }
}