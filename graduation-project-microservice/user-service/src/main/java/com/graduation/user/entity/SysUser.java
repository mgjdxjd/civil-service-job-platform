// 系统用户实体类：存储用户基本信息、角色和画像数据
package com.graduation.user.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonProperty.Access;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.Data;

@Data
@TableName("sys_user")
@JsonPropertyOrder({"id", "username", "password", "roleId", "major", "education", "graduateStatus", "area", "status"})
public class SysUser {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String username;

    // WRITE_ONLY 表示：反序列化（接收请求）时读取，序列化（返回响应）时忽略
    @JsonProperty(access = Access.WRITE_ONLY)
    private String password;

    // 角色ID，固定为1（普通用户）
    private Long roleId = 1L;

    // 用户画像字段
    private String major;
    private String education;
    private String graduateStatus;
    private String area;

    // 后台管理字段
    private Integer status;
}

