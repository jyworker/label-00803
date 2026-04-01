package com.link.system.vo;

import lombok.Data;

import java.util.List;

/**
 * 用户信息 VO
 */
@Data
public class UserInfoVO {

    private Long id;
    private String username;
    private String nickname;
    private String email;
    private String phone;
    private String avatar;
    private Integer gender;
    private List<String> roles;
    private List<String> permissions;
    private List<MenuTreeVO> menus;
}
