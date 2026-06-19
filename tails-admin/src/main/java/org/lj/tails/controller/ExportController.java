package org.lj.tails.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.Workbook;
import org.lj.tails.pojo.Result;
import org.lj.tails.service.ExportService;
import org.lj.tails.utils.ExcelExportUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

/**
 * 数据导出控制器
 * 提供 Excel 和 PDF 导出功能
 */
@Tag(name = "08-数据导出", description = "提供学员、员工、考勤、班级、部门、论坛、日志等数据的Excel导出功能")
@Slf4j
@RestController
@RequestMapping("/export")
public class ExportController {

    @Autowired
    private ExportService exportService;

    /**
     * 导出学员信息为 Excel
     */
    @Operation(summary = "导出学员信息", description = "导出学员信息为Excel文件，支持按班级和姓名筛选")
    @GetMapping("/students")
    public ResponseEntity<byte[]> exportStudents(
            @Parameter(description = "班级ID") 
            @RequestParam(required = false) Integer clazzId,
            @Parameter(description = "学员姓名（模糊查询）") 
            @RequestParam(required = false) String name) {
        try {
            log.info("导出学员信息, clazzId: {}, name: {}", clazzId, name);

            // 获取学员数据
            List<Map<String, Object>> studentList = exportService.getStudentExportData(clazzId, name);

            // 定义表头
            List<String> headers = List.of(
                    "序号", "姓名", "学号", "性别", "手机号", "身份证号",
                    "学历", "班级", "入学日期", "违纪次数", "违纪扣分"
            );

            // 生成 Excel
            byte[] excelData = ExcelExportUtil.generateExcel("学员信息", headers, studentList);

            // 设置响应头
            String filename = generateFilename("学员信息");
            return createExcelResponse(excelData, filename);

        } catch (Exception e) {
            log.error("导出学员信息失败", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * 导出员工信息为 Excel
     */
    @Operation(summary = "导出员工信息", description = "导出员工信息为Excel文件，支持按部门和姓名筛选")
    @GetMapping("/employees")
    public ResponseEntity<byte[]> exportEmployees(
            @Parameter(description = "部门ID") 
            @RequestParam(required = false) Integer deptId,
            @Parameter(description = "员工姓名（模糊查询）") 
            @RequestParam(required = false) String name) {
        try {
            log.info("导出员工信息, deptId: {}, name: {}", deptId, name);

            // 获取员工数据
            List<Map<String, Object>> employeeList = exportService.getEmployeeExportData(deptId, name);

            // 定义表头
            List<String> headers = List.of(
                    "序号", "姓名", "用户名", "性别", "手机号", "职位",
                    "部门", "入职日期", "角色类型"
            );

            // 生成 Excel
            byte[] excelData = ExcelExportUtil.generateExcel("员工信息", headers, employeeList);

            // 设置响应头
            String filename = generateFilename("员工信息");
            return createExcelResponse(excelData, filename);

        } catch (Exception e) {
            log.error("导出员工信息失败", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * 导出考勤记录为 Excel
     */
    @Operation(summary = "导出考勤记录", description = "导出考勤记录为Excel文件，支持按学员姓名和日期筛选")
    @GetMapping("/attendance")
    public ResponseEntity<byte[]> exportAttendance(
            @Parameter(description = "学员姓名（模糊查询）") 
            @RequestParam(required = false) String name,
            @Parameter(description = "考勤日期（格式：yyyy-MM-dd）") 
            @RequestParam(required = false) String date) {
        try {
            log.info("导出考勤记录, name: {}, date: {}", name, date);

            List<Map<String, Object>> attendanceList = exportService.getAttendanceExportData(name, date);

            // 定义表头
            List<String> headers = List.of(
                    "序号", "学员姓名", "班级", "日期", "状态", "签到时间", "签退时间"
            );

            // 生成 Excel
            byte[] excelData = ExcelExportUtil.generateExcel("考勤记录", headers, attendanceList);

            // 设置响应头
            String filename = generateFilename("考勤记录");
            return createExcelResponse(excelData, filename);

        } catch (Exception e) {
            log.error("导出考勤记录失败", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * 导出班级信息为 Excel
     */
    @Operation(summary = "导出班级信息", description = "导出所有班级信息为Excel文件")
    @GetMapping("/classes")
    public ResponseEntity<byte[]> exportClasses() {
        try {
            log.info("导出班级信息");

            // 获取班级数据
            List<Map<String, Object>> classList = exportService.getClassExportData();

            // 定义表头
            List<String> headers = List.of(
                    "序号", "班级名称", "开班时间", "结课时间", "班主任", "学员人数"
            );

            // 生成 Excel
            byte[] excelData = ExcelExportUtil.generateExcel("班级信息", headers, classList);

            // 设置响应头
            String filename = generateFilename("班级信息");
            return createExcelResponse(excelData, filename);

        } catch (Exception e) {
            log.error("导出班级信息失败", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * 导出部门信息为 Excel
     */
    @Operation(summary = "导出部门信息", description = "导出所有部门信息为Excel文件")
    @GetMapping("/depts")
    public ResponseEntity<byte[]> exportDepts() {
        try {
            log.info("导出部门信息");

            // 获取部门数据
            List<Map<String, Object>> deptList = exportService.getDeptExportData();

            // 定义表头
            List<String> headers = List.of(
                    "序号", "部门名称", "员工人数"
            );

            // 生成 Excel
            byte[] excelData = ExcelExportUtil.generateExcel("部门信息", headers, deptList);

            // 设置响应头
            String filename = generateFilename("部门信息");
            return createExcelResponse(excelData, filename);

        } catch (Exception e) {
            log.error("导出部门信息失败", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * 导出论坛帖子为 Excel
     */
    @Operation(summary = "导出论坛帖子", description = "导出所有论坛帖子为Excel文件")
    @GetMapping("/forums")
    public ResponseEntity<byte[]> exportForums() {
        try {
            log.info("导出论坛帖子");

            // 获取论坛数据
            List<Map<String, Object>> forumList = exportService.getForumExportData();

            // 定义表头
            List<String> headers = List.of(
                    "序号", "标题", "内容", "发布人", "发布时间"
            );

            // 生成 Excel
            byte[] excelData = ExcelExportUtil.generateExcel("论坛帖子", headers, forumList);

            // 设置响应头
            String filename = generateFilename("论坛帖子");
            return createExcelResponse(excelData, filename);

        } catch (Exception e) {
            log.error("导出论坛帖子失败", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * 导出操作日志为 Excel
     */
    @Operation(summary = "导出操作日志", description = "导出所有操作日志为Excel文件")
    @GetMapping("/logs")
    public ResponseEntity<byte[]> exportLogs() {
        try {
            log.info("导出操作日志");

            // 获取日志数据
            List<Map<String, Object>> logList = exportService.getLogExportData();

            // 定义表头
            List<String> headers = List.of(
                    "序号", "操作人", "操作类", "方法名", "请求参数", "执行时长(ms)", "操作时间"
            );

            // 生成 Excel
            byte[] excelData = ExcelExportUtil.generateExcel("操作日志", headers, logList);

            // 设置响应头
            String filename = generateFilename("操作日志");
            return createExcelResponse(excelData, filename);

        } catch (Exception e) {
            log.error("导出操作日志失败", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * 生成文件名（带时间戳）
     */
    private String generateFilename(String prefix) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        return prefix + "_" + timestamp + ".xlsx";
    }

    /**
     * 创建 Excel 响应
     */
    private ResponseEntity<byte[]> createExcelResponse(byte[] data, String filename) {
        try {
            // URL 编码文件名（支持中文）
            String encodedFilename = URLEncoder.encode(filename, StandardCharsets.UTF_8).replaceAll("\\+", "%20");

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.setContentDispositionFormData("attachment", encodedFilename);
            headers.set("Access-Control-Expose-Headers", "Content-Disposition");
            headers.setContentLength(data.length);

            return new ResponseEntity<>(data, headers, HttpStatus.OK);
        } catch (Exception e) {
            log.error("创建响应失败", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
