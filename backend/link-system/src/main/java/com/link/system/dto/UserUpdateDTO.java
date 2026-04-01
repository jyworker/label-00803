package com.link.system.dto;

import lombok.Data;

import java.util.List;

/**
 * 用户更新 DTO
 */
@Data
public class UserUpdateDTO {

    private String nickname;
    private String email;
    private String phone;
    private Integer gender;
    private Integer status;
    private List<Long> roleIds;
}
