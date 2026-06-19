package org.lj.tails.service.Impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import org.lj.tails.exception.BusinessException;
import org.lj.tails.mapper.PortraitMapper;
import org.lj.tails.pojo.PageResult;
import org.lj.tails.pojo.PortraitDetailVO;
import org.lj.tails.pojo.PortraitOverviewVO;
import org.lj.tails.pojo.PortraitQueryDTO;
import org.lj.tails.pojo.PortraitStudentVO;
import org.lj.tails.pojo.PortraitWarningQueryDTO;
import org.lj.tails.pojo.PortraitWarningVO;
import org.lj.tails.service.PortraitService;
import org.lj.tails.utils.CurrentHolder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class PortraitServiceImpl implements PortraitService {
    private static final String ROLE_STUDENT = "学员";
    private static final String ROLE_TYPE_SUPER_ADMIN = "超级管理员";

    @Autowired
    private PortraitMapper portraitMapper;

    @Override
    public PortraitOverviewVO getOverview(PortraitQueryDTO query) {
        PortraitQueryDTO scopedQuery = applyScope(query);
        return portraitMapper.getOverview(scopedQuery);
    }

    @Override
    public List<Map<String, Object>> getRiskDistribution(PortraitQueryDTO query) {
        PortraitQueryDTO scopedQuery = applyScope(query);
        return portraitMapper.getRiskDistribution(scopedQuery);
    }

    @Override
    public List<Map<String, Object>> getClazzRiskRank(PortraitQueryDTO query) {
        PortraitQueryDTO scopedQuery = applyScope(query);
        return portraitMapper.getClazzRiskRank(scopedQuery);
    }

    @Override
    public List<Map<String, Object>> getWarningTrend(PortraitQueryDTO query) {
        PortraitQueryDTO scopedQuery = applyScope(query);
        YearMonth endMonth = YearMonth.parse(scopedQuery.getMonth());
        List<Map<String, Object>> result = new ArrayList<>();
        for (int i = 5; i >= 0; i--) {
            PortraitQueryDTO monthQuery = copyQuery(scopedQuery);
            monthQuery.setMonth(endMonth.minusMonths(i).toString());
            PortraitOverviewVO overview = portraitMapper.getOverview(monthQuery);
            Map<String, Object> item = new HashMap<>();
            item.put("month", monthQuery.getMonth());
            item.put("warningCount", overview == null || overview.getWarningCount() == null ? 0 : overview.getWarningCount());
            result.add(item);
        }
        return result;
    }

    @Override
    public PageResult<PortraitStudentVO> listStudents(PortraitQueryDTO query) {
        PortraitQueryDTO scopedQuery = applyScope(query);
        PageHelper.startPage(scopedQuery.getPage(), scopedQuery.getPageSize());
        Page<PortraitStudentVO> page = (Page<PortraitStudentVO>) portraitMapper.listStudents(scopedQuery);
        return new PageResult<>(page.getTotal(), page.getResult());
    }

    @Override
    public PortraitDetailVO getStudentDetail(Integer studentId, PortraitQueryDTO query) {
        PortraitQueryDTO scopedQuery = applyScope(query);
        scopedQuery.setStudentId(studentId);
        PortraitDetailVO detail = portraitMapper.getStudentDetail(studentId, scopedQuery);
        if (detail == null) {
            throw new BusinessException("学员画像不存在");
        }
        return detail;
    }

    @Override
    public PageResult<PortraitWarningVO> listWarnings(PortraitWarningQueryDTO query) {
        PortraitWarningQueryDTO scopedQuery = applyScope(query);
        portraitMapper.syncWarningRecords(scopedQuery);
        PageHelper.startPage(scopedQuery.getPage(), scopedQuery.getPageSize());
        Page<PortraitWarningVO> page = (Page<PortraitWarningVO>) portraitMapper.listWarnings(scopedQuery);
        return new PageResult<>(page.getTotal(), page.getResult());
    }

    @Override
    public void handleWarning(Integer studentId, String warningType, String warningMonth) {
        PortraitWarningQueryDTO query = new PortraitWarningQueryDTO();
        query.setStudentId(studentId);
        query.setWarningType(warningType);
        query.setMonth(normalizeMonth(warningMonth));
        PortraitWarningQueryDTO scopedQuery = applyScope(query);
        portraitMapper.syncWarningRecords(scopedQuery);
        int count = portraitMapper.countWarningForHandle(scopedQuery);
        if (count == 0) {
            throw new BusinessException("预警记录不存在");
        }
        Integer handlerId = CurrentHolder.getCurrentId();
        if (handlerId == null) {
            throw new BusinessException("当前登录信息失效，请重新登录");
        }
        int updated = portraitMapper.handleWarning(scopedQuery.getStudentId(), scopedQuery.getWarningType(), scopedQuery.getMonth(), handlerId);
        if (updated == 0) {
            throw new BusinessException("预警已处理或不存在");
        }
    }

    private PortraitQueryDTO applyScope(PortraitQueryDTO query) {
        ensureManageAccess();
        PortraitQueryDTO scopedQuery = query == null ? new PortraitQueryDTO() : query;
        scopedQuery.setMonth(normalizeMonth(scopedQuery.getMonth()));
        if (!isSuperAdmin()) {
            Integer currentClazzId = CurrentHolder.getCurrentClazzId();
            if (currentClazzId == null) {
                throw new BusinessException("当前账号未绑定班级，无法查看画像数据");
            }
            scopedQuery.setClazzId(currentClazzId);
        }
        return scopedQuery;
    }

    private PortraitWarningQueryDTO applyScope(PortraitWarningQueryDTO query) {
        ensureManageAccess();
        PortraitWarningQueryDTO scopedQuery = query == null ? new PortraitWarningQueryDTO() : query;
        scopedQuery.setMonth(normalizeMonth(scopedQuery.getMonth()));
        if (!isSuperAdmin()) {
            Integer currentClazzId = CurrentHolder.getCurrentClazzId();
            if (currentClazzId == null) {
                throw new BusinessException("当前账号未绑定班级，无法查看画像数据");
            }
            scopedQuery.setClazzId(currentClazzId);
        }
        return scopedQuery;
    }

    private void ensureManageAccess() {
        String role = CurrentHolder.getCurrentRole();
        if (ROLE_STUDENT.equals(role) || role == null || role.isEmpty()) {
            throw new BusinessException("无权限访问画像管理接口");
        }
    }

    private boolean isSuperAdmin() {
        return ROLE_TYPE_SUPER_ADMIN.equals(CurrentHolder.getCurrentRoleType());
    }

    private String normalizeMonth(String month) {
        if (month == null || month.isBlank()) {
            return YearMonth.now().toString();
        }
        try {
            return YearMonth.parse(month).toString();
        } catch (Exception e) {
            throw new BusinessException("month格式应为yyyy-MM");
        }
    }

    private PortraitQueryDTO copyQuery(PortraitQueryDTO query) {
        PortraitQueryDTO copy = new PortraitQueryDTO();
        copy.setStudentId(query.getStudentId());
        copy.setName(query.getName());
        copy.setClazzId(query.getClazzId());
        copy.setMonth(query.getMonth());
        copy.setRiskLevel(query.getRiskLevel());
        copy.setPage(query.getPage());
        copy.setPageSize(query.getPageSize());
        return copy;
    }
}
