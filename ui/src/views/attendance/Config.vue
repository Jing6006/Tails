<script setup>
import { onMounted, ref } from "vue";
import request from "@/utils/request";
import { ElMessage } from "element-plus";

const attendanceConfig = ref({
  workStartTime: "09:00",
  workEndTime: "18:00",
});

const loadAttendanceConfig = async () => {
  try {
    const res = await request.get("/mobile/attendance/config");
    if (res && res.code === 1 && res.data) {
      attendanceConfig.value = res.data;
    }
  } catch (err) {
    console.error("加载考勤配置失败", err);
  }
};

const saveAttendanceConfig = async () => {
  try {
    const res = await request.post(
      "/mobile/attendance/config",
      attendanceConfig.value
    );
    if (res && res.code === 1) {
      ElMessage.success("保存成功");
    } else {
      ElMessage.error(res.msg || "保存失败");
    }
  } catch (err) {
    ElMessage.error("保存失败，请检查后端接口");
  }
};

onMounted(() => {
  loadAttendanceConfig();
});
</script>

<template>
  <div class="attendance-container">
    <div class="page-header">
      <span class="title">考勤规则设置</span>
    </div>

    <el-card>
      <div style="padding: 20px; max-width: 500px">
        <el-form label-width="120px">
          <el-form-item label="规定上班时间">
            <el-time-picker
              v-model="attendanceConfig.workStartTime"
              value-format="HH:mm"
              format="HH:mm"
              placeholder="选择时间"
            />
          </el-form-item>
          <el-form-item label="规定下班时间">
            <el-time-picker
              v-model="attendanceConfig.workEndTime"
              value-format="HH:mm"
              format="HH:mm"
              placeholder="选择时间"
            />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="saveAttendanceConfig"
              >应用配置</el-button
            >
          </el-form-item>
        </el-form>
        <div style="margin-top: 20px; color: #909399; font-size: 14px">
          <p>* 设置后，学生端打卡界面将同步更新规定上下班时间。</p>
          <p>* 迟到判断将基于“规定上班时间”进行计算。</p>
        </div>
      </div>
    </el-card>
  </div>
</template>

<style scoped>
.attendance-container {
  padding: 20px;
}
.page-header {
  margin-bottom: 20px;
  font-weight: bold;
  font-size: 18px;
  border-left: 4px solid #409eff;
  padding-left: 10px;
}
</style>
