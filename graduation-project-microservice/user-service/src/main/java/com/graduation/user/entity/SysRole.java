// 系统角色实体类：定义用户角色类型和权限标识
package com.graduation.user.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("sys_role")
public class SysRole {
    private Long id;
    private String roleName;
    private String roleCode;
}
