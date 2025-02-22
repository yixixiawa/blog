import axios, { Axios } from "axios";

let baseURL = "http://localhost:8080";

// 获取首页数据
const getIndexData = (axios: Axios) => {
  return axios.get(baseURL + "/api/index");
};

// 后端该做的事情了,录入接口
const postIndexData = (axios:Axios, data:any) => {
  return axios.post(baseURL + "/api/post", data);
};

export { getIndexData, postIndexData };