import axios from "axios";

const api = axios.create({
  baseURL: "https://secure-auth-system-migj.onrender.com/api",
  headers: {
    "Content-Type": "application/json",
  },
});

export default api;