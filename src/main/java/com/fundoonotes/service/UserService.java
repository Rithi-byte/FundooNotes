package com.fundoonotes.service;

import com.fundoonotes.dto.request.LoginRequestDto;
import com.fundoonotes.dto.request.UserRegisterRequestDto;
import com.fundoonotes.dto.response.LoginResponseDto;
import com.fundoonotes.dto.response.UserResponseDto;
import com.fundoonotes.dto.request.ResetPasswordRequestDto;
import com.fundoonotes.dto.response.MessageResponseDto;

/*
Implement UserService and UserController.
*/
public interface UserService {

    UserResponseDto register(UserRegisterRequestDto requestDto);

    LoginResponseDto login(LoginRequestDto requestDto);

    UserResponseDto getProfile(Long userId);

    MessageResponseDto verifyAccount(String verificationToken);

    MessageResponseDto forgotPassword(String email);

    MessageResponseDto resetPassword(ResetPasswordRequestDto requestDto);

    MessageResponseDto logout(String authorizationHeader);
}
