package org.lj.tails.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.lj.tails.pojo.PortraitDetailVO;
import org.lj.tails.pojo.PortraitOverviewVO;
import org.lj.tails.pojo.PortraitQueryDTO;
import org.lj.tails.pojo.PortraitStudentVO;
import org.lj.tails.pojo.PortraitWarningQueryDTO;
import org.lj.tails.pojo.PortraitWarningVO;

import java.util.List;
import java.util.Map;

@Mapper
public interface PortraitMapper {
    PortraitOverviewVO getOverview(@Param("query") PortraitQueryDTO query);

    List<Map<String, Object>> getRiskDistribution(@Param("query") PortraitQueryDTO query);

    List<Map<String, Object>> getClazzRiskRank(@Param("query") PortraitQueryDTO query);

    List<Map<String, Object>> getWarningTrend(@Param("query") PortraitQueryDTO query);

    List<PortraitStudentVO> listStudents(@Param("query") PortraitQueryDTO query);

    PortraitDetailVO getStudentDetail(@Param("studentId") Integer studentId, @Param("query") PortraitQueryDTO query);

    void syncWarningRecords(@Param("query") PortraitWarningQueryDTO query);

    int countWarningForHandle(@Param("query") PortraitWarningQueryDTO query);

    int handleWarning(@Param("studentId") Integer studentId,
                      @Param("warningType") String warningType,
                      @Param("warningMonth") String warningMonth,
                      @Param("handlerId") Integer handlerId);

    List<PortraitWarningVO> listWarnings(@Param("query") PortraitWarningQueryDTO query);
}
