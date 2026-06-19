package org.lj.tails.service;

import org.lj.tails.pojo.PageResult;
import org.lj.tails.pojo.PortraitDetailVO;
import org.lj.tails.pojo.PortraitOverviewVO;
import org.lj.tails.pojo.PortraitQueryDTO;
import org.lj.tails.pojo.PortraitStudentVO;
import org.lj.tails.pojo.PortraitWarningQueryDTO;
import org.lj.tails.pojo.PortraitWarningVO;

import java.util.List;
import java.util.Map;

public interface PortraitService {
    PortraitOverviewVO getOverview(PortraitQueryDTO query);

    List<Map<String, Object>> getRiskDistribution(PortraitQueryDTO query);

    List<Map<String, Object>> getClazzRiskRank(PortraitQueryDTO query);

    List<Map<String, Object>> getWarningTrend(PortraitQueryDTO query);

    PageResult<PortraitStudentVO> listStudents(PortraitQueryDTO query);

    PortraitDetailVO getStudentDetail(Integer studentId, PortraitQueryDTO query);

    PageResult<PortraitWarningVO> listWarnings(PortraitWarningQueryDTO query);

    void handleWarning(Integer studentId, String warningType, String warningMonth);
}
