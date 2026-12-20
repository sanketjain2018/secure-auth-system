import { useNavigate } from "react-router-dom";
import {
  ShieldCheck,
  Users,
  LayoutDashboard,
  Settings,
  LogOut,
  Activity,
  UserCheck,
} from "lucide-react";

export default function AdminDashboard() {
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

      <nav className="bg-slate-950 text-white px-6 py-4">
        <div className="max-w-7xl mx-auto flex justify-between items-center">

          <div className="flex items-center gap-3">
            <ShieldCheck size={28} className="text-indigo-400" />

            <span className="text-xl font-bold">
              SecureAuth Admin
            </span>
          </div>

          <button
            onClick={handleLogout}
            className="flex items-center gap-2 text-red-300 hover:text-red-200 font-semibold text-sm"
          >
            <LogOut size={18} />
            Logout
          </button>

        </div>
      </nav>

      <main className="max-w-7xl mx-auto px-6 py-10">

        <p className="text-indigo-600 font-semibold text-sm">
          ADMINISTRATION
        </p>

        <h1 className="text-3xl font-bold text-slate-900 mt-2">
          Admin Dashboard
        </h1>

        <p className="text-slate-500 mt-2">
          Welcome, {user.fullName || "Administrator"}.
          Manage users and monitor your authentication platform.
        </p>

        <div className="grid sm:grid-cols-2 lg:grid-cols-3 gap-6 mt-10">

          <div className="bg-white p-7 rounded-2xl border border-slate-200 shadow-sm">
            <div className="bg-indigo-50 p-3 rounded-xl w-fit">
              <Users size={28} className="text-indigo-600" />
            </div>

            <h3 className="text-lg font-bold mt-5">
              User Management
            </h3>

            <p className="text-slate-500 text-sm mt-2">
              View and manage registered users.
            </p>

            <button
              onClick={() => navigate("/admin/users")}
              className="mt-5 text-indigo-600 font-semibold text-sm"
            >
              Manage Users →
            </button>
          </div>

          <div className="bg-white p-7 rounded-2xl border border-slate-200 shadow-sm">
            <div className="bg-green-50 p-3 rounded-xl w-fit">
              <UserCheck size={28} className="text-green-600" />
            </div>

            <h3 className="text-lg font-bold mt-5">
              Account Monitoring
            </h3>

            <p className="text-slate-500 text-sm mt-2">
              Monitor user account status and access.
            </p>
          </div>

          <div className="bg-white p-7 rounded-2xl border border-slate-200 shadow-sm">
            <div className="bg-purple-50 p-3 rounded-xl w-fit">
              <Activity size={28} className="text-purple-600" />
            </div>

            <h3 className="text-lg font-bold mt-5">
              Security Monitoring
            </h3>

            <p className="text-slate-500 text-sm mt-2">
              Monitor authentication and security events.
            </p>
          </div>

        </div>

      </main>
    </div>
  );
}