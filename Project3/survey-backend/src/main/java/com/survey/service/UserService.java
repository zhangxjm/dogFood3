package com.survey.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.survey.dto.LoginDTO;
import com.survey.dto.RegisterDTO;
import com.survey.entity.User;

/**
 * 用户服务接口
 */
public interface UserService extends IService<User> {

    /**
     * 用户注册
     * @param registerDTO 注册参数
     * @return 用户信息
     */
    User register(RegisterDTO registerDTO);

    /**
     * 用户登录
     * @param loginDTO 登录参数
     * @return JWT Token
     */
    String login(LoginDTO loginDTO);

    /**
     * 根据用户名查询用户
     * @param username 用户名
     * @return 用户信息
     */
    User getByUsername(String username);
}
