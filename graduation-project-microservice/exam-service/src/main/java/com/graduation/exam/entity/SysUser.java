// 系统用户DTO类：用于跨服务调用时传递用户基本信息
package com.graduation.exam.entity;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.Data;

@Data
@JsonPropertyOrder({"id", "username", "password", "roleId", "major", "education", "graduateStatus", "area"})
public class SysUser {
    private Long id;
    private String username;
    private String password;
    private Long roleId;
    private String major;
    private String education;
    private String graduateStatus;
    private String area;
}
