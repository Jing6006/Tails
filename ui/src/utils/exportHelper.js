/**
 * 导出功能的通用方法
 * 用于各个管理页面的导出按钮
 */

import { ElMessage } from "element-plus";
import { Download } from "@element-plus/icons-vue";

/**
 * 创建导出处理函数
 * @param exportApi - 导出API函数
 * @param filename - 导出的文件名
 * @returns 导出处理函数
 */
export const createExportHandler = (exportApi, filename = "数据") => {
  return async (params = {}) => {
    try {
      ElMessage.info("正在导出，请稍候...");
      const res = await exportApi(params);

      const blob = new Blob([res]);
      const url = window.URL.createObjectURL(blob);
      const link = document.createElement("a");
      link.href = url;
      link.download = `${filename}_${new Date().toLocaleDateString()}.xlsx`;
      document.body.appendChild(link);
      link.click();
      document.body.removeChild(link);
      window.URL.revokeObjectURL(url);

      ElMessage.success("导出成功");
    } catch (error) {
      console.error("导出失败:", error);
      ElMessage.error("导出失败");
    }
  };
};

export { Download };
