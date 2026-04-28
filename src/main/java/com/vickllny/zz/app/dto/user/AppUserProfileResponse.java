package com.vickllny.zz.app.dto.user;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 用户信息响应。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AppUserProfileResponse {

    private Long id;
    private String phone;
    private String nickname;
    private String avatarUrl;
}
