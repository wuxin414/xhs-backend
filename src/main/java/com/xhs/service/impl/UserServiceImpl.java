package com.xhs.service.impl;

import com.xhs.mapper.UserMapper;
import com.xhs.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
}