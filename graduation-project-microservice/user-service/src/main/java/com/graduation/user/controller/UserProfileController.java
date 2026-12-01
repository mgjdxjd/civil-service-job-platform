// 用户资料控制器：管理用户个人资料、收藏功能及信息同步
package com.graduation.user.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.graduation.common.Result;
import com.graduation.user.entity.SysUser;
import com.graduation.user.entity.UserFavorite;
import com.graduation.user.entity.UserProfile;
import com.graduation.user.service.UserFavoriteService;
import com.graduation.user.service.UserProfileService;
import com.graduation.user.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

/**
 * 用户个人中心接口
 */
@RestController
@RequestMapping("/user/profile")
public class UserProfileController {

    @Autowired
    private UserProfileService userProfileService;

    @Autowired
    private UserFavoriteService userFavoriteService;

    @Autowired
    private UserService userService;

    /**
     * 获取用户个人资料
     */
    @GetMapping("/{userId}")
    public Result<UserProfile> getProfile(@PathVariable Long userId) {
        UserProfile profile = userProfileService.lambdaQuery()
                .eq(UserProfile::getUserId, userId)
                .one();
        return profile != null ? Result.success(profile) : Result.success(null);
    }

    /**
     * 创建或更新用户个人资料
     */
    @PostMapping("/save")
    public Result<String> saveProfile(@RequestBody UserProfile profile) {
        if (profile.getUserId() == null) {
            return Result.error(400, "用户ID不能为空");
        }

        // 转换英文值为中文（学历、应届状态等）
        if (profile.getEducation() != null) {
            profile.setEducation(convertEducationToChinese(profile.getEducation()));
        }
        if (profile.getExamType() != null) {
            profile.setExamType(convertExamTypeToChinese(profile.getExamType()));
        }

        // 1. 更新 user_profile 表
        UserProfile exist = userProfileService.lambdaQuery()
                .eq(UserProfile::getUserId, profile.getUserId())
                .one();

        if (exist != null) {
            // 更新
            profile.setId(exist.getId());
            profile.setUpdateTime(new Date());
            userProfileService.updateById(profile);
        } else {
            // 新增
            profile.setCreateTime(new Date());
            profile.setUpdateTime(new Date());
            userProfileService.save(profile);
        }

        // 2. 同步更新 sys_user 表中的画像字段
        SysUser sysUser = userService.getById(profile.getUserId());
        if (sysUser != null) {
            boolean needUpdate = false;
            
            // 同步学历
            if (profile.getEducation() != null) {
                sysUser.setEducation(profile.getEducation());
                needUpdate = true;
            }
            
            // 同步专业
            if (profile.getMajor() != null) {
                sysUser.setMajor(profile.getMajor());
                needUpdate = true;
            }
            
            // 同步应届状态
            if (profile.getIsFresh() != null) {
                sysUser.setGraduateStatus(profile.getIsFresh() == 1 ? "应届" : "非应届");
                needUpdate = true;
            }
            
            // 同步地区
            if (profile.getTargetArea() != null) {
                sysUser.setArea(profile.getTargetArea());
                needUpdate = true;
            }
            
            // 如果有字段需要同步，则更新 sys_user 表
            if (needUpdate) {
                userService.updateById(sysUser);
            }
        }

        return Result.success("保存成功");
    }

    /**
     * 转换学历英文值为中文
     */
    private String convertEducationToChinese(String education) {
        if (education == null) return null;
        switch (education) {
            case "high_school": return "高中及以下";
            case "college": return "大专";
            case "bachelor": return "本科";
            case "master": return "硕士";
            case "doctor": return "博士";
            default: return education; // 如果已经是中文，直接返回
        }
    }

    /**
     * 转换考试类型（如果有英文值的话）
     */
    private String convertExamTypeToChinese(String examType) {
        if (examType == null) return null;
        // 如果已经是中文，直接返回
        return examType;
    }

    /**
     * 收藏岗位/学习资源
     */
    @PostMapping("/favorite")
    public Result<String> addFavorite(@RequestBody UserFavorite favorite) {
        try {
            if (favorite.getUserId() == null) {
                return Result.error(400, "参数错误");
            }

            // 判断是岗位收藏还是资源收藏
            if (favorite.getPostId() != null) {
                // 岗位收藏
                UserFavorite exist = userFavoriteService.lambdaQuery()
                        .eq(UserFavorite::getUserId, favorite.getUserId())
                        .eq(UserFavorite::getPostId, favorite.getPostId())
                        .one();

                if (exist != null) {
                    return Result.error(400, "已收藏该岗位");
                }

                favorite.setFavoriteType("post");
                favorite.setCreateTime(new Date());
                userFavoriteService.save(favorite);
                return Result.success("收藏成功");
            } else if (favorite.getResourceId() != null) {
                // 学习资源收藏
                UserFavorite exist = userFavoriteService.lambdaQuery()
                        .eq(UserFavorite::getUserId, favorite.getUserId())
                        .eq(UserFavorite::getResourceId, favorite.getResourceId())
                        .one();

                if (exist != null) {
                    return Result.error(400, "已收藏该资源");
                }

                favorite.setFavoriteType("resource");
                favorite.setCreateTime(new Date());
                userFavoriteService.save(favorite);
                return Result.success("收藏成功");
            } else {
                return Result.error(400, "参数错误");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error(500, "收藏失败: " + e.getMessage());
        }
    }

    /**
     * 取消收藏（岗位或资源）
     */
    @DeleteMapping("/favorite/{userId}")
    public Result<String> removeFavorite(
            @PathVariable Long userId,
            @RequestParam(required = false) Long postId,
            @RequestParam(required = false) Long resourceId) {
        
        if (postId != null) {
            userFavoriteService.lambdaUpdate()
                    .eq(UserFavorite::getUserId, userId)
                    .eq(UserFavorite::getPostId, postId)
                    .remove();
            return Result.success("取消收藏成功");
        } else if (resourceId != null) {
            userFavoriteService.lambdaUpdate()
                    .eq(UserFavorite::getUserId, userId)
                    .eq(UserFavorite::getResourceId, resourceId)
                    .remove();
            return Result.success("取消收藏成功");
        } else {
            return Result.error(400, "参数错误");
        }
    }

    /**
     * 获取用户收藏列表
     */
    @GetMapping("/favorites/{userId}")
    public Result<List<UserFavorite>> getFavorites(
            @PathVariable Long userId,
            @RequestParam(required = false) String favoriteType) {
        
        LambdaQueryWrapper<UserFavorite> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserFavorite::getUserId, userId);
        
        if (favoriteType != null && !favoriteType.isEmpty()) {
            wrapper.eq(UserFavorite::getFavoriteType, favoriteType);
        }
        
        wrapper.orderByDesc(UserFavorite::getCreateTime);
        
        List<UserFavorite> list = userFavoriteService.list(wrapper);
        return Result.success(list);
    }
}

/**
 * 用户收藏接口（独立路径供Feign调用）
 */
@RestController
@RequestMapping("/user/favorite")
class UserFavoriteController {

    @Autowired
    private UserFavoriteService userFavoriteService;

    /**
     * 获取岗位收藏数（供其他服务调用）
     */
    @GetMapping("/count/{postId}")
    public Result<Long> getPostFavoriteCount(@PathVariable Long postId) {
        long count = userFavoriteService.lambdaQuery()
                .eq(UserFavorite::getPostId, postId)
                .count();
        return Result.success(count);
    }
}
