package com.scm.user.service;

/**
 * 密码重置服务接口
 */
public interface PasswordResetService {
    
    /**
     * 发送密码重置验证码到用户邮箱
     * @param email 用户邮箱
     * @return 是否发送成功
     */
    boolean sendResetCode(String email);
    
    /**
     * 验证密码重置验证码是否有效
     * @param email 用户邮箱
     * @param code 验证码
     * @return 验证码是否有效
     */
    boolean verifyResetCode(String email, String code);
    
    /**
     * 重置用户密码
     * @param email 用户邮箱
     * @param code 验证码
     * @param newPassword 新密码
     * @return 密码重置是否成功
     */
    boolean resetPassword(String email, String code, String newPassword);
}
