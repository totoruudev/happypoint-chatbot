package com.happypoint.app.controller;

import com.happypoint.app.dto.LoginRequestDto;
import com.happypoint.app.dto.SignupRequestDto;
import com.happypoint.app.entity.User;
import com.happypoint.app.service.UserService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
@RequestMapping("/user")
public class UserController {

    private final UserService userService;

    // 본인인증 페이지
    @GetMapping("/join")
    public String join() {
        return "user/join";
    }

    // 회원가입 페이지(회원가입 폼 구현)
    @GetMapping("/signup")
    public String signupForm(Model model) {
        model.addAttribute("signupRequestDto", new SignupRequestDto()); // 모델에 User 객체 추가
        return "user/signup";
    }

    // 회원가입 성공 -> 로그인 페이지로 리다이렉트
    @PostMapping("/signup")
    public String signupSubmit(@ModelAttribute SignupRequestDto signupRequestDto) {
        userService.join(signupRequestDto);
        return "redirect:/user/login";
    }

    // 로그인 페이지(로그인 폼 구현)
    @GetMapping("/login")
    public String loginForm() {
        return "user/login";
    }

    // 로그인 페이지(검증)
    @PostMapping("/login")
    public String login(@ModelAttribute LoginRequestDto loginRequestDto,
                        HttpSession httpSession) {
        User user = userService.login(loginRequestDto);
        if (user != null) {
            httpSession.setAttribute("loginUser", user);
            return "redirect:/";
        } else {
            return "redirect:/user/login";
        }

    }

    // 로그아웃 기능
    @GetMapping("/logout")
    public String logout(HttpSession httpSession) {
        httpSession.invalidate();
        return "redirect:/";
    }

    // 마이페이지
    @GetMapping("/mypage")
    public String myPage(HttpSession httpSession, Model model) {
        User user = (User) httpSession.getAttribute("loginUser");
        model.addAttribute("user", user);
        return "user/mypage";
    }

    // 회원정보 수정 폼 구현
    @GetMapping("/edit")
    public String editForm(HttpSession httpSession, Model model) {
        User user = (User) httpSession.getAttribute("loginUser");
        model.addAttribute("user", user);
        return "user/user-edit";
    }

    // 회원정보 수정하고 마이페이지로 리다이렉트
    @PostMapping("/edit")
    public String edit(User user, HttpSession httpSession) {
        userService.update(user);
        httpSession.setAttribute("loginUser", user); // 갱신
        return "redirect:/user/mypage";
    }

    // 회원 탈퇴 페이지 구현
    @GetMapping("/delete")
    public String deletePage() {
        return "user/delete";
    }

    // 회원 탈퇴 작업
    @PostMapping("/delete")
    public String delete(HttpSession httpSession) {
        User user = (User) httpSession.getAttribute("loginUser");
        userService.delete(user.getNo());
        httpSession.invalidate();
        return "redirect:/";
    }

    // AJAX용 아이디 중복 확인
    // @ResponseBody로 JSON으로 응답 받음
    @GetMapping("/checkId")
    @ResponseBody
    public boolean checkDuplicateId(@RequestParam("id") String id) {
        return userService.idCheck(id); // true이면 이미 존재함
    }
}
