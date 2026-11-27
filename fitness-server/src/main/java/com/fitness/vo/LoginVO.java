package com.fitness.vo;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "登录结果")
public class LoginVO {

    @Schema(description = "JWT，未绑定时为空")
    private String token;
    @Schema(description = "固定为 Bearer")
    private String tokenType = "Bearer";
    @Schema(description = "有效期（毫秒）")
    private Long expiresIn;
    private Long userId;
    @Schema(description = "STUDENT / TEACHER")
    private String role;
    private String name;
    private String studentNo;
    private String avatar;
    private String grade;
    private String className;
    @Schema(description = "是否需要先绑定学号（微信未绑定学生时为 true）")
    private Boolean needBind = false;

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getTokenType() {
        return tokenType;
    }

    public void setTokenType(String tokenType) {
        this.tokenType = tokenType;
    }

    public Long getExpiresIn() {
        return expiresIn;
    }

    public void setExpiresIn(Long expiresIn) {
        this.expiresIn = expiresIn;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getStudentNo() {
        return studentNo;
    }

    public void setStudentNo(String studentNo) {
        this.studentNo = studentNo;
    }

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }

    public String getGrade() {
        return grade;
    }

    public void setGrade(String grade) {
        this.grade = grade;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public Boolean getNeedBind() {
        return needBind;
    }

    public void setNeedBind(Boolean needBind) {
        this.needBind = needBind;
    }
}
