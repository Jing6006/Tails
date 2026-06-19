<script setup>
import { onMounted, ref } from "vue";
import request from "@/utils/request";
import { ElMessage } from "element-plus";
import { Search, Refresh } from "@element-plus/icons-vue";

const loading = ref(false);
const tableData = ref([]);
const total = ref(0);
const page = ref(1);
const pageSize = ref(10);

const searchForm = ref({
  name: "",
});

const loadData = async () => {
  loading.value = true;
  try {
    const params = {
      page: page.value,
      pageSize: pageSize.value,
      name: searchForm.value.name,
    };
    const res = await request.get("/mobile/leave/list", { params });
    if (res && res.code === 1) {
      tableData.value = res.data.rows || [];
      total.value = res.data.total || 0;
    } else {
      ElMessage.error(res.msg || "数据加载异常");
    }
  } catch (err) {
    ElMessage.error("加载失败");
  } finally {
    loading.value = false;
  }
};

const handleAudit = async (id, status) => {
  try {
    const res = await request.put("/mobile/leave/audit", { id, status });
    if (res.code === 1) {
      ElMessage.success("审批成功");
      loadData();
    }
  } catch (err) {
    ElMessage.error("审批失败");
  }
};

const resetSearch = () => {
  searchForm.value = { name: "" };
  loadData();
};

const handleSizeChange = (val) => {
  pageSize.value = val;
  loadData();
};

const handleCurrentChange = (val) => {
  page.value = val;
  loadData();
};

onMounted(() => {
  loadData();
});
</script>

<template>
  <div class="attendance-container">
    <div class="page-header">
      <span class="title">请假审批待办</span>
    </div>

    <el-card>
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

      <el-table :data="tableData" v-loading="loading" border stripe>
        <el-table-column
          prop="studentId"
          label="学号"
          width="120"
          align="center"
        />
        <el-table-column
          prop="studentName"
          label="姓名"
          width="120"
          align="center"
        />
        <el-table-column
          prop="startTime"
          label="开始时间"
          align="center"
          width="160"
        />
        <el-table-column
          prop="endTime"
          label="结束时间"
          align="center"
          width="160"
        />
        <el-table-column
          prop="reason"
          label="请假原因"
          align="center"
          show-overflow-tooltip
        />
        <el-table-column label="状态" align="center" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.status === 0" type="warning">待审批</el-tag>
            <el-tag v-else-if="row.status === 1" type="success">已批准</el-tag>
            <el-tag v-else type="danger">已驳回</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" align="center" width="150">
          <template #default="{ row }">
            <div v-if="row.status === 0">
              <el-button link type="primary" @click="handleAudit(row.id, 1)"
                >批准</el-button
              >
              <el-button link type="danger" @click="handleAudit(row.id, 2)"
                >驳回</el-button
              >
            </div>
            <span v-else>-</span>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        style="margin-top: 20px; justify-content: flex-end"
        v-model:current-page="page"
        v-model:page-size="pageSize"
        layout="total, sizes, prev, pager, next"
        :total="total"
        :page-sizes="[10, 20, 50]"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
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
