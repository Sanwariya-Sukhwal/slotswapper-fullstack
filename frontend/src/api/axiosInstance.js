
// src/api/axiosInstance.js
import axios from "axios";

const instance = axios.create({
  baseURL: "http://localhost:8080/api",
});

// Attach token & userId automatically
instance.interceptors.request.use((config) => {
  const token = localStorage.getItem("token");
  const userId = localStorage.getItem("userId");

  if (token) config.headers.Authorization = `Bearer ${token}`;
  if (userId) config.headers["X-USER-ID"] = userId;

  return config;
});

export default instance;
