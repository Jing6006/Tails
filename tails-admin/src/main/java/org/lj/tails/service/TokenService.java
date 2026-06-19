package org.lj.tails.service;

public interface TokenService {
    void saveToken(String token, Integer userId, String username, String role, String roleType, Integer clazzId);
    boolean validateToken(String token);
    void removeToken(String token);
    Integer getUserIdFromToken(String token);
    String getUsernameFromToken(String token);
    String getRoleFromToken(String token);
    String getRoleTypeFromToken(String token);
    Integer getClazzIdFromToken(String token);
    void refreshToken(String token);
    long getRemainingTime(String token);
    boolean checkAndRenewToken(String token);
}
