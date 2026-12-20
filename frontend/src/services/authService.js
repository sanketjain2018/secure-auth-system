import api from "./api";

export const authService = {
  register: async (data) => {
    const response = await api.post("/auth/register", data);
    return response.data;
  },

  login: async (data) => {
    const response = await api.post("/auth/login", data);
    return response.data;
  },

  logout: async (refreshToken) => {
    const response = await api.post("/auth/logout", { refreshToken });
    return response.data;
  },

  verifyEmail: async (token) => {
    const response = await api.get("/auth/verify-email", {
      params: { token },
    });
    return response.data;
  },

  resendVerification: async (email) => {
    const response = await api.post("/auth/resend-verification", { email });
    return response.data;
  },

  forgotPassword: async (email) => {
    const response = await api.post("/auth/forgot-password", { email });
    return response.data;
  },

  resetPassword: async (token, newPassword) => {
    const response = await api.post("/auth/reset-password", {
      token,
      newPassword,
    });
    return response.data;
  },

  exchangeGoogleCode: async (code) => {
  const response = await api.post("/auth/oauth2/exchange", {
    code,
  });

  return response.data;
},

// ADMIN USER MANAGEMENT

getAllUsers: async () => {
  const response = await api.get("/admin/users");
  return response.data;
},

getUserById: async (id) => {
  const response = await api.get(`/admin/users/${id}`);
  return response.data;
},

updateUser: async (id, data) => {
  const response = await api.put(`/admin/users/${id}`, data);
  return response.data;
},

updateUserStatus: async (id, enabled) => {
  const response = await api.patch(`/admin/users/${id}/status`, {
    enabled,
  });
  return response.data;
},

updateUserRole: async (id, role) => {
  const response = await api.patch(`/admin/users/${id}/role`, {
    role,
  });
  return response.data;
},
};