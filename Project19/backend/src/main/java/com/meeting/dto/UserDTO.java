package com.meeting.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 用户DTO
 * 
 * @author Meeting Room System
 */
@Data
public class UserDTO {

    /**
     * 用户名
     */
    @NotBlank(message = "用户名不能为空")
    private String username;

    /**
     * 密码
     */
    private String password;

    /**
     * 真实姓名
     */
    @NotBlank(message = "真实姓名不能为空")
    private String realName;

    /**
     * 邮箱
     */
    private String email;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 部门
     */
    private String department;

    /**
     * 角色ID
     */
    private Long roleId;
}
