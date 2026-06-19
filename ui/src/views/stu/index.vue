<script setup>
import { onMounted, ref } from "vue";
import request from "@/utils/request";
import { ElMessage } from "element-plus";
import {
  Search,
  Refresh,
  Plus,
  Delete,
  Edit,
  Download,
} from "@element-plus/icons-vue";
import { exportStudentsApi, downloadFile } from "@/api/export";

// 1. 基础状态
const loading = ref(false);
const tableData = ref([]);
const total = ref(0);
const page = ref(1);
const pageSize = ref(10);
const clazzList = ref([]); // 班级列表
const dialogVisible = ref(false); // 弹窗显示
const studentForm = ref({
  id: "",
  name: "",
  no: "",
  gender: 1,
  phone: "",
  idCard: "",
  isCollege: 0,
  address: "",
  degree: 4,
  graduationDate: "",
  clazzId: "",
  username: "",
  password: "",
});

const perfDialogVisible = ref(false);
const perfForm = ref({ id: "", score: 0, reason: "" });
const openPerfDialog = (row) => {
  perfForm.value = { id: row.id, score: 0, reason: "" };
  perfDialogVisible.value = true;
};
const submitPerfDeduct = async () => {
  try {
    const res = await request.post("/students/performance/deduct", {
      studentId: perfForm.value.id,
      score: perfForm.value.score,
      reason: perfForm.value.reason,
    });
    if (res.code === 1) {
      ElMessage.success("扣分成功");
      perfDialogVisible.value = false;
      loadData();
    } else {
      ElMessage.error(res.msg || "扣分失败");
    }
  } catch (e) {
    ElMessage.error("接口异常");
  }
};

const studentFormRef = ref(null);
const studentRules = {
  name: [{ required: true, message: "请输入姓名", trigger: "blur" }],
  no: [
    { required: true, message: "请输入学号", trigger: "blur" },
    { max: 20, message: "学号长度不能超过20位", trigger: "blur" },
  ],
  username: [
    { required: true, message: "请输入账号", trigger: "blur" },
    { max: 20, message: "账号长度不能超过20位", trigger: "blur" },
  ],
  password: [
    { required: true, message: "请输入密码", trigger: "blur" },
    { min: 6, max: 20, message: "密码长度在6-20位之间", trigger: "blur" },
  ],
  phone: [
    {
      pattern: /^1[3-9]\d{9}$/,
      message: "请输入正确的手机号",
      trigger: "blur",
    },
  ],
  idCard: [
    {
      pattern: /(^\d{15}$)|(^\d{18}$)|(^\d{17}(\d|X|x)$)/,
      message: "请输入正确的身份证号",
      trigger: "blur",
    },
  ],
};

// 加载班级列表
const loadClazzList = async () => {
  const res = await request.get("/clazzs/all");
  if (res.code === 1) clazzList.value = res.data;
};

// 导出学员信息
const handleExport = async () => {
  try {
    ElMessage.info("正在导出，请稍候...");
    const res = await exportStudentsApi({
      name: searchForm.value.name,
    });
    downloadFile(res, "学员信息.xlsx");
    ElMessage.success("导出成功");
  } catch (error) {
    ElMessage.error("导出失败");
  }
};

// 2. 搜索表单
const searchForm = ref({
  name: "",
});

// 3. 加载数据核心逻辑
const loadData = async () => {
  loading.value = true;
  try {
    const params = {
      page: page.value,
      pageSize: pageSize.value,
      name: searchForm.value.name,
    };
    const res = await request.get("/students", { params });
    if (res && res.code === 1) {
      tableData.value = res.data.rows || [];
      total.value = res.data.total || 0;
    } else {
      ElMessage.error(res.msg || "数据加载异常");
    }
  } catch (err) {
    ElMessage.error("加载失败，请检查后端接口");
  } finally {
    loading.value = false;
  }
};

// 新增学员
const addStudent = () => {
  studentForm.value = {
    id: "",
    name: "",
    no: "",
    gender: 1,
    phone: "",
    idCard: "",
    isCollege: 0,
    address: "",
    degree: 4,
    graduationDate: "",
    clazzId: "",
    username: "",
    password: "",
  };
  dialogVisible.value = true;
};

// 修改学员
const editStudent = (row) => {
  studentForm.value = { ...row };
  dialogVisible.value = true;
};

// 保存学员
const saveStudent = async () => {
  if (!studentFormRef.value) return;

  await studentFormRef.value.validate(async (valid) => {
    if (!valid) return;

    try {
      const res = studentForm.value.id
        ? await request.put("/students", studentForm.value)
        : await request.post("/students", studentForm.value);

      if (res.code === 1) {
        ElMessage.success("保存成功");
        dialogVisible.value = false;
        loadData();
      } else {
        ElMessage.error(res.msg || "操作失败");
      }
    } catch (err) {
      ElMessage.error("操作异常");
    }
  });
};

// 删除学员
const deleteStudent = async (id) => {
  try {
    await request.delete(`/students/${id}`);
    ElMessage.success("删除成功");
    loadData();
  } catch (err) {
    ElMessage.error("删除失败");
  }
};

// 重置搜索
const resetSearch = () => {
  searchForm.value = { name: "" };
  loadData();
};

onMounted(() => {
  loadData();
  loadClazzList();
});
</script>

<template>
  <div class="page-shell">
    <header class="page-header">
      <div class="page-header__text">
        <div class="page-header__eyebrow">Students · 学员</div>
        <h1 class="page-header__title">学员基本信息</h1>
        <p class="page-header__desc">维护学员档案、所属班级与违纪绩效记录。</p>
      </div>
      <div class="page-header__actions">
        <el-button :icon="Download" @click="handleExport">导出 Excel</el-button>
        <el-button type="primary" :icon="Plus" @click="addStudent"
          >新增学员</el-button
        >
      </div>
    </header>

    <div class="panel-toolbar">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="姓名">
          <el-input
            v-model="searchForm.name"
            placeholder="搜索姓名"
            clearable
          />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" :icon="Search" @click="loadData"
            >查询</el-button
          >
          <el-button :icon="Refresh" @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="panel-card">
      <!-- 数据表格 -->
      <el-table :data="tableData" v-loading="loading" border stripe>
        <el-table-column prop="no" label="学号" width="100" align="center" />
        <el-table-column prop="name" label="姓名" width="120" align="center" />
        <el-table-column prop="gender" label="性别" width="80" align="center">
          <template #default="{ row }">{{
            row.gender === 1 ? "男" : "女"
          }}</template>
        </el-table-column>
        <el-table-column prop="phone" label="手机号" align="center" />
        <el-table-column prop="clazzName" label="所属班级" align="center" />
        <el-table-column label="绩效分" align="center">
          <template #default="{ row }">{{
            100 - (row.violationScore || 0)
          }}</template>
        </el-table-column>
        <el-table-column prop="createTime" label="入学时间" align="center" />
        <el-table-column label="操作" align="center" width="220">
          <template #default="{ row }">
            <el-button
              link
              type="primary"
              :icon="Edit"
              @click="editStudent(row)"
              >编辑</el-button
            >
            <el-button
              link
              type="danger"
              :icon="Delete"
              @click="deleteStudent(row.id)"
              >删除</el-button
            >
            <el-button link type="warning" @click="openPerfDialog(row)"
              >绩效扣分</el-button
            >
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <el-pagination
        style="margin-top: 20px; justify-content: flex-end"
        v-model:current-page="page"
        v-model:page-size="pageSize"
        layout="total, prev, pager, next"
        :total="total"
        @current-change="loadData"
      />

      <!-- 新增/修改对话框 -->
      <el-dialog
        v-model="dialogVisible"
        :title="studentForm.id ? '修改学员' : '新增学员'"
        width="700px"
      >
        <el-form
          ref="studentFormRef"
          :model="studentForm"
          :rules="studentRules"
          label-width="100px"
          :inline="true"
        >
          <el-divider content-position="left">基础信息</el-divider>
          <el-form-item label="姓名" prop="name" style="width: 45%">
            <el-input
              v-model="studentForm.name"
              maxlength="10"
              show-word-limit
            />
          </el-form-item>
          <el-form-item label="学号" prop="no" style="width: 45%">
            <el-input v-model="studentForm.no" maxlength="20" show-word-limit />
          </el-form-item>
          <el-form-item label="性别" style="width: 45%">
            <el-radio-group v-model="studentForm.gender">
              <el-radio :label="1">男</el-radio>
              <el-radio :label="2">女</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="手机号" prop="phone" style="width: 45%">
            <el-input v-model="studentForm.phone" maxlength="11" />
          </el-form-item>

          <el-divider content-position="left">账户信息</el-divider>
          <el-form-item label="账号" prop="username" style="width: 45%">
            <el-input
              v-model="studentForm.username"
              maxlength="20"
              show-word-limit
              placeholder="登录账号"
            />
          </el-form-item>
          <el-form-item label="密码" prop="password" style="width: 45%">
            <el-input
              v-model="studentForm.password"
              maxlength="20"
              type="password"
              show-password
              placeholder="登录密码"
            />
          </el-form-item>

          <el-divider content-position="left">详细信息</el-divider>
          <el-form-item label="身份证号" prop="idCard" style="width: 45%">
            <el-input v-model="studentForm.idCard" maxlength="18" />
          </el-form-item>
          <el-form-item label="学历" style="width: 45%">
            <el-select v-model="studentForm.degree" style="width: 100%">
              <el-option label="初中" :value="1" />
              <el-option label="高中" :value="2" />
              <el-option label="大专" :value="3" />
              <el-option label="本科" :value="4" />
              <el-option label="硕士" :value="5" />
              <el-option label="博士" :value="6" />
            </el-select>
          </el-form-item>
          <el-form-item label="来自院校" style="width: 45%">
            <el-radio-group v-model="studentForm.isCollege">
              <el-radio :label="1">是</el-radio>
              <el-radio :label="0">否</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="毕业时间" style="width: 45%">
            <el-date-picker
              v-model="studentForm.graduationDate"
              type="date"
              value-format="YYYY-MM-DD"
              style="width: 100%"
            />
          </el-form-item>
          <el-form-item label="班级" style="width: 45%">
            <el-select
              v-model="studentForm.clazzId"
              placeholder="请选择班级"
              style="width: 100%"
            >
              <el-option
                v-for="c in clazzList"
                :key="c.id"
                :label="c.name"
                :value="c.id"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="联系地址" style="width: 92%">
            <el-input v-model="studentForm.address" type="textarea" />
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="saveStudent">确定</el-button>
        </template>
      </el-dialog>

      <!-- 绩效扣分弹窗 -->
      <el-dialog v-model="perfDialogVisible" title="绩效扣分" width="500px">
        <el-form :model="perfForm" label-width="80px">
          <el-form-item label="扣分">
            <el-input-number v-model="perfForm.score" :min="1" :max="100" />
          </el-form-item>
          <el-form-item label="原因">
            <el-input v-model="perfForm.reason" type="textarea" />
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="perfDialogVisible = false">取消</el-button>
          <el-button type="warning" @click="submitPerfDeduct">提交</el-button>
        </template>
      </el-dialog>
    </div>
  </div>
</template>

<style scoped></style>
