import request from "@/utils/request";

//登录
export const loginApi = (data) => request.post("/login", data);

//登出 - 新增
export const logoutApi = () => request.post("/login/logout");

//获取用户信息 - 可选
export const getUserInfoApi = () => request.get("/login/userinfo");
