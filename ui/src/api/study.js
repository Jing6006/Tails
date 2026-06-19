import request from "@/utils/request";

export const getStudyCategoryListApi = () => request.get("/study/categories");

export const getStudyUploadSignatureApi = (data) =>
  request.post("/study/upload/signature", data);

export const saveStudyVideoApi = (data) => request.post("/study/videos", data);

export const getStudyVideoPageApi = (params) =>
  request.get("/study/videos", { params });

export const getStudyVideoDetailApi = (id) =>
  request.get(`/study/videos/${id}`);

export const getStudyVideoProgressPageApi = (id, params) =>
  request.get(`/study/videos/${id}/progress`, { params });

export const deleteStudyVideoApi = (id) =>
  request.delete(`/study/videos/${id}`);

export const getStudentCategoryListApi = () =>
  request.get("/student/video-station/categories");

export const getStudentVideoPageApi = (params) =>
  request.get("/student/video-station/videos", { params });

export const getStudentVideoDetailApi = (id) =>
  request.get(`/student/video-station/videos/${id}`);

export const reportStudentVideoProgressApi = (id, data) =>
  request.post(`/student/video-station/videos/${id}/progress`, data);
