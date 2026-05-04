package com.community.dto;

import lombok.Data;

@Data
public class LoginVO {
    private Long userId;
    private String username;
    private String realName;
    private String avatar;
    private String role;
    private String token;
}
