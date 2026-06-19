package org.lj.tails.utils;

import org.lj.tails.exception.BusinessException;
import org.springframework.stereotype.Component;

@Component
public class VideoPermissionHelper {
    private static final String ROLE_STUDENT = "学员";

    public void checkTeacherAccess() {
        String role = CurrentHolder.getCurrentRole();
        if (ROLE_STUDENT.equals(role) || role == null || role.isEmpty()) {
            throw new BusinessException("无权限访问教师端接口");
        }
    }

    public void checkStudentAccess() {
        String role = CurrentHolder.getCurrentRole();
        if (!ROLE_STUDENT.equals(role)) {
            throw new BusinessException("无权限访问学员端接口");
        }
    }
}
