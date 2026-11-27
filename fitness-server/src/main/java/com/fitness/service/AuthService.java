package com.fitness.service;

import com.fitness.dto.AdminLoginDTO;
import com.fitness.dto.ChangePasswordDTO;
import com.fitness.dto.WxBindDTO;
import com.fitness.dto.WxLoginDTO;
import com.fitness.vo.LoginVO;
import com.fitness.vo.UserInfoVO;

/**
 * 认证服务（接口 #1–#6）
 */
public interface AuthService {

    LoginVO wxLogin(WxLoginDTO dto);

    LoginVO wxBind(WxBindDTO dto);

    LoginVO adminLogin(AdminLoginDTO dto, String ip);

    void logout();

    void changePassword(ChangePasswordDTO dto);

    UserInfoVO currentUser();
}
