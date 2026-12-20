import { useNavigate } from "react-router-dom";
import {
  ShieldCheck,
  LayoutDashboard,
  User,
  Settings,
  LogOut,
  LockKeyhole,
  Activity,
  Mail,
} from "lucide-react";

export default function DashboardPage() {
  const navigate = useNavigate();

  const user = JSON.parse(sessionStorage.getItem("user") || "{}");

  const handleLogout = async () => {
    const refreshToken = sessionStorage.getItem("refreshToken");

    try {
      if (refreshToken) {
        const { authService } = await import("../../services/authService");
        await authService.logout(refreshToken);
      }
    } catch (error) {
      console.error("Logout API error:", error);
    } finally {
      sessionStorage.clear();
      navigate("/login", { replace: true });
    }
  };

  return (
    <div className="min-h-screen bg-slate-100">

      {/* NAVBAR */}
      <nav className="bg-white border-b border-slate-200 px-6 py-4">
        <div className="max-w-7xl mx-auto flex justify-between items-center">

          <div className="flex items-center gap-3">
            <div className="bg-indigo-600 text-white p-2 rounded-xl">
              <ShieldCheck size={25} />
            </div>
            <span className="text-xl font-bold text-slate-900">
              SecureAuth
            </span>
          </div>

          <div className="flex items-center gap-5">
            <span className="hidden sm:block text-sm text-slate-600">
              Welcome, {user.fullName || "User"}
            </span>

            <button
              onClick={handleLogout}
              className="flex items-center gap-2 text-red-600 hover:text-red-700 font-semibold text-sm"
            >
              <LogOut size={18} />
              Logout
            </button>
          </div>

        </div>
      </nav>

      {/* MAIN CONTENT */}
      <main className="max-w-7xl mx-auto px-6 py-10">

        <div className="mb-10">
          <p className="text-indigo-600 font-semibold text-sm">
            USER PORTAL
          </p>

          <h1 className="text-3xl font-bold text-slate-900 mt-2">
            Welcome back, {user.fullName || "User"}!
          </h1>

          <p className="text-slate-500 mt-2">
            Manage your account and security settings from your dashboard.
          </p>
        </div>

        {/* STATISTICS */}
        <div className="grid sm:grid-cols-2 lg:grid-cols-3 gap-6">

          <div className="bg-white p-6 rounded-2xl shadow-sm border border-slate-200">
            <div className="bg-indigo-50 w-fit p-3 rounded-xl">
              <User className="text-indigo-600" size={25} />
            </div>

            <h3 className="text-slate-500 mt-5 text-sm">
              Account Holder
            </h3>

            <p className="text-xl font-bold text-slate-900 mt-1">
              {user.fullName || "User"}
            </p>
          </div>

          <div className="bg-white p-6 rounded-2xl shadow-sm border border-slate-200">
            <div className="bg-green-50 w-fit p-3 rounded-xl">
              <Mail className="text-green-600" size={25} />
            </div>

            <h3 className="text-slate-500 mt-5 text-sm">
              Registered Email
            </h3>

            <p className="text-lg font-bold text-slate-900 mt-1 break-all">
              {user.email || "Not available"}
            </p>
          </div>

          <div className="bg-white p-6 rounded-2xl shadow-sm border border-slate-200">
            <div className="bg-purple-50 w-fit p-3 rounded-xl">
              <ShieldCheck className="text-purple-600" size={25} />
            </div>

            <h3 className="text-slate-500 mt-5 text-sm">
              Account Role
            </h3>

            <p className="text-xl font-bold text-slate-900 mt-1">
              {user.role || "USER"}
            </p>
          </div>

        </div>

        {/* QUICK ACTIONS */}
        <h2 className="text-xl font-bold text-slate-900 mt-12 mb-5">
          Account Management
        </h2>

        <div className="grid sm:grid-cols-2 lg:grid-cols-3 gap-6">

          <button
            onClick={() => navigate("/profile")}
            className="bg-white border border-slate-200 rounded-2xl p-6 text-left hover:shadow-lg transition"
          >
            <User className="text-indigo-600" size={28} />

            <h3 className="font-bold text-lg mt-4">
              My Profile
            </h3>

            <p className="text-slate-500 text-sm mt-2">
              View and manage your personal information.
            </p>
          </button>

          <button
            onClick={() => navigate("/security")}
            className="bg-white border border-slate-200 rounded-2xl p-6 text-left hover:shadow-lg transition"
          >
            <LockKeyhole className="text-green-600" size={28} />

            <h3 className="font-bold text-lg mt-4">
              Security Settings
            </h3>

            <p className="text-slate-500 text-sm mt-2">
              Manage your password and account security.
            </p>
          </button>

          <div className="bg-white border border-slate-200 rounded-2xl p-6">
            <Activity className="text-purple-600" size={28} />

            <h3 className="font-bold text-lg mt-4">
              Account Activity
            </h3>

            <p className="text-slate-500 text-sm mt-2">
              Monitor your account and authentication activity.
            </p>
          </div>

        </div>

      </main>
    </div>
  );
}