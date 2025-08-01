package com.happypoint.app.service;

import com.happypoint.app.dto.LoginRequestDto;
import com.happypoint.app.dto.SignupRequestDto;
import com.happypoint.app.entity.User;
import com.happypoint.app.repository.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final BCryptPasswordEncoder bCryptPasswordEncoder;


    public UserService(UserRepository userRepository, BCryptPasswordEncoder bCryptPasswordEncoder) {
        this.userRepository = userRepository;
        this.bCryptPasswordEncoder = bCryptPasswordEncoder;
    }

    // 회원가입
    public User join(SignupRequestDto signupRequestDto) {
        User user = new User();
        user.setId(signupRequestDto.getId());
        user.setPassword(bCryptPasswordEncoder.encode(signupRequestDto.getPassword()));
        user.setUsername(signupRequestDto.getUsername());
        user.setTel(signupRequestDto.getTel());
        user.setEmail(signupRequestDto.getEmail());

        return userRepository.save(user);
    }

    // 로그인
    public User login(LoginRequestDto loginRequestDto) {
        return userRepository.findById(loginRequestDto.getId()).filter(
                        m -> bCryptPasswordEncoder.matches(loginRequestDto.getPassword(), m.getPassword()))
                .orElse(null);
    }

    // 마이페이지
    public User getUserById(String id) {
        return userRepository.findById(id).orElse(null);
    }

    // 회원 정보 검색
    public User getUserByNo(Long no) {
        return userRepository.findByNo(no).orElse(null);
    }

    // 회원 정보 변경
    public User update(User user) {
        return userRepository.save(user);
    }

    // 비밀번호 변경
    public void updatePassword(User user) {
        user.setPassword(bCryptPasswordEncoder.encode(user.getPassword()));
        userRepository.save(user);
    }

    // 회원 탈퇴
    public void delete(Long no) {
        userRepository.deleteById(no);
    }

    public List<User> getUserList() {
        return userRepository.findAll();
    }

    public boolean idCheck(String id) {
        return userRepository.existsById(id);
    }
}