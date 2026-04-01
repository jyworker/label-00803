package com.link.system.vo;

import lombok.Data;

import java.util.List;

/**
 * 菜单树 VO
 */
@Data
public class MenuTreeVO {

    private Long id;
    private String menuName;
    private Long parentId;
    private String path;
    private String component;
    private String perms;
    private String icon;
    private String menuType;
    private Integer sort;
    private Integer visible;
    private Integer status;
    private List<MenuTreeVO> children;
}
