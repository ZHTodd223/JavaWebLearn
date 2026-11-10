import axios from 'axios';

//创建axios实例
const request = axios.create({
  baseURL: '/api',
  timeout: 5000,
});

request.interceptors.request.use((config) => {
  const token = sessionStorage.getItem('token');
  if (token) config.headers.token = token;
  return config;
});

// 响应拦截器
request.interceptors.response.use(
  (response)=>{
    return response.data;
  },
  (error)=>{
    if (error.response?.status === 401) {
      sessionStorage.removeItem('token');
      if (window.location.pathname !== '/login') window.location.assign('/login');
    }
    return Promise.reject(error);
  }
);

export default request;
