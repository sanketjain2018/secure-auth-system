import { useEffect, useMemo, useState } from "react";
import { Link } from "react-router-dom";
import {
  ArrowLeft,
  Search,
  Users,
  ShieldCheck,
  UserCheck,
  UserX,
  RefreshCw,
  Edit,
  X,
  Save,
} from "lucide-react";

import { authService } from "../../services/authService";

export default function UserManagementPage() {
  const [users, setUsers] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [search, setSearch] = useState("");
  const [editingUser, setEditingUser] = useState(null);
  const [saving, setSaving] = useState(false);

  const [editForm, setEditForm] = useState({
    fullName: "",
    email: "",
  });

  const fetchUsers = async () => {
    try {
      setLoading(true);
      setError("");

      const response = await authService.getAllUsers();

      const userList = Array.isArray(response)
        ? response
        : response.content || response.users || [];

      setUsers(userList);
    } catch (err) {
      setError(
        err.response?.data?.message ||
          "Unable to load users. Please try again."
      );
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchUsers();
  }, []);

  const filteredUsers = useMemo(() => {
    const keyword = search.toLowerCase().trim();

    return users.filter(
      (user) =>
        user.fullName?.toLowerCase().includes(keyword) ||
        user.email?.toLowerCase().includes(keyword) ||
        user.role?.toLowerCase().includes(keyword)
    );
  }, [users, search]);

  const totalUsers = users.length;
  const activeUsers = users.filter((user) => user.enabled).length;
  const inactiveUsers = users.filter((user) => !user.enabled).length;
  const adminUsers = users.filter((user) => user.role === "ADMIN").length;

  const handleStatusChange = async (user) => {
    const action = user.enabled ? "deactivate" : "activate";

    if (!window.confirm(`Are you sure you want to ${action} this user?`)) {
      return;
    }

    try {
      await authService.updateUserStatus(user.id, !user.enabled);
      await fetchUsers();
    } catch (err) {
      alert(
        err.response?.data?.message || "Unable to update user status."
      );
    }
  };

  const handleRoleChange = async (user, role) => {
    if (user.role === role) return;

    if (
      !window.confirm(
        `Are you sure you want to change this user's role to ${role}?`
      )
    ) {
      return;
    }

    try {
      await authService.updateUserRole(user.id, role);
      await fetchUsers();
    } catch (err) {
      alert(
        err.response?.data?.message || "Unable to update user role."
      );
    }
  };

  const openEditModal = (user) => {
    setEditingUser(user);

    setEditForm({
      fullName: user.fullName || "",
      email: user.email || "",
    });
  };

  const handleEditSubmit = async (e) => {
    e.preventDefault();

    if (!editingUser) return;

    try {
      setSaving(true);

      await authService.updateUser(editingUser.id, {
        fullName: editForm.fullName.trim(),
        email: editForm.email.trim(),
      });

      setEditingUser(null);
      await fetchUsers();
    } catch (err) {
      alert(
        err.response?.data?.message || "Unable to update user information."
      );
    } finally {
      setSaving(false);
    }
  };

  return (
    <div className="min-h-screen bg-slate-100">

      {/* HEADER */}
      <header className="bg-white border-b border-slate-200 px-6 py-5">
        <div className="max-w-7xl mx-auto flex items-center justify-between">

          <div>
            <Link
              to="/admin/dashboard"
              className="flex items-center gap-2 text-sm text-indigo-600 mb-2"
            >
              <ArrowLeft size={16} />
              Back to Dashboard
            </Link>

            <h1 className="text-2xl font-bold text-slate-900">
              User Management
            </h1>

            <p className="text-sm text-slate-500 mt-1">
              Manage users, permissions and account status.
            </p>
          </div>

          <button
            onClick={fetchUsers}
            disabled={loading}
            className="flex items-center gap-2 rounded-lg bg-indigo-600 px-4 py-3 text-white hover:bg-indigo-700 disabled:opacity-60"
          >
            <RefreshCw size={17} />
            Refresh
          </button>

        </div>
      </header>

      <main className="max-w-7xl mx-auto p-6">

        {/* STATISTICS */}
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-5 mb-8">

          <StatCard
            title="Total Users"
            value={totalUsers}
            icon={<Users size={23} />}
          />

          <StatCard
            title="Active Users"
            value={activeUsers}
            icon={<UserCheck size={23} />}
          />

          <StatCard
            title="Inactive Users"
            value={inactiveUsers}
            icon={<UserX size={23} />}
          />

          <StatCard
            title="Administrators"
            value={adminUsers}
            icon={<ShieldCheck size={23} />}
          />

        </div>

        {/* USER TABLE */}
        <div className="bg-white rounded-2xl shadow-sm border border-slate-200 overflow-hidden">

          <div className="p-5 border-b border-slate-200 flex flex-col sm:flex-row gap-4 justify-between">

            <div>
              <h2 className="text-lg font-bold text-slate-900">
                Registered Users
              </h2>

              <p className="text-sm text-slate-500 mt-1">
                Manage registered accounts.
              </p>
            </div>

            <div className="relative w-full sm:w-80">
              <Search
                size={18}
                className="absolute left-3 top-1/2 -translate-y-1/2 text-slate-400"
              />

              <input
                type="text"
                value={search}
                onChange={(e) => setSearch(e.target.value)}
                placeholder="Search users..."
                className="w-full rounded-lg border border-slate-300 py-3 pl-10 pr-4 outline-none focus:border-indigo-500"
              />
            </div>

          </div>

          {error && (
            <div className="m-5 rounded-lg bg-red-50 border border-red-200 p-4 text-sm text-red-600">
              {error}
            </div>
          )}

          {loading ? (
            <div className="p-16 text-center text-slate-500">
              Loading users...
            </div>
          ) : filteredUsers.length === 0 ? (
            <div className="p-16 text-center text-slate-500">
              No users found.
            </div>
          ) : (

            <div className="overflow-x-auto">

              <table className="w-full text-left">

                <thead className="bg-slate-50 text-xs uppercase text-slate-500">
                  <tr>
                    <th className="px-6 py-4">User</th>
                    <th className="px-6 py-4">Role</th>
                    <th className="px-6 py-4">Status</th>
                    <th className="px-6 py-4">Joined</th>
                    <th className="px-6 py-4">Actions</th>
                  </tr>
                </thead>

                <tbody className="divide-y divide-slate-100">

                  {filteredUsers.map((user) => (

                    <tr key={user.id} className="hover:bg-slate-50">

                      {/* USER */}
                      <td className="px-6 py-4">

                        <div className="flex items-center gap-3">

                          <div className="w-10 h-10 rounded-full bg-indigo-100 text-indigo-700 flex items-center justify-center font-bold">
                            {user.fullName?.charAt(0)?.toUpperCase() || "U"}
                          </div>

                          <div>
                            <p className="font-semibold text-slate-800">
                              {user.fullName}
                            </p>

                            <p className="text-sm text-slate-500">
                              {user.email}
                            </p>
                          </div>

                        </div>

                      </td>

                      {/* ROLE */}
                      <td className="px-6 py-4">

                        <select
                          value={user.role}
                          onChange={(e) =>
                            handleRoleChange(user, e.target.value)
                          }
                          className="rounded-lg border border-slate-300 px-3 py-2 text-sm outline-none focus:border-indigo-500"
                        >
                          <option value="USER">USER</option>
                          <option value="ADMIN">ADMIN</option>
                        </select>

                      </td>

                      {/* STATUS */}
                      <td className="px-6 py-4">

                        <span
                          className={`px-3 py-1 rounded-full text-xs font-semibold ${
                            user.enabled
                              ? "bg-green-100 text-green-700"
                              : "bg-red-100 text-red-700"
                          }`}
                        >
                          {user.enabled ? "Active" : "Inactive"}
                        </span>

                      </td>

                      {/* JOINED */}
                      <td className="px-6 py-4 text-sm text-slate-500">
                        {user.createdAt
                          ? new Date(user.createdAt).toLocaleDateString()
                          : "N/A"}
                      </td>

                      {/* ACTIONS */}
                      <td className="px-6 py-4">

                        <div className="flex items-center gap-3">

                          <button
                            onClick={() => openEditModal(user)}
                            title="Edit user"
                            className="text-indigo-600 hover:text-indigo-800"
                          >
                            <Edit size={18} />
                          </button>

                          <button
                            onClick={() => handleStatusChange(user)}
                            title={user.enabled ? "Deactivate" : "Activate"}
                            className={
                              user.enabled
                                ? "text-red-500 hover:text-red-700"
                                : "text-green-600 hover:text-green-800"
                            }
                          >
                            {user.enabled ? (
                              <UserX size={18} />
                            ) : (
                              <UserCheck size={18} />
                            )}
                          </button>

                        </div>

                      </td>

                    </tr>

                  ))}

                </tbody>

              </table>

            </div>

          )}

          <div className="border-t border-slate-200 px-6 py-4 text-sm text-slate-500">
            Showing {filteredUsers.length} of {totalUsers} users
          </div>

        </div>

      </main>

      {/* EDIT USER MODAL */}
      {editingUser && (

        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/50 p-4">

          <div className="w-full max-w-md rounded-2xl bg-white p-6 shadow-xl">

            <div className="flex items-center justify-between mb-6">

              <h2 className="text-xl font-bold text-slate-900">
                Edit User
              </h2>

              <button
                onClick={() => setEditingUser(null)}
                className="text-slate-400 hover:text-red-500"
              >
                <X size={22} />
              </button>

            </div>

            <form onSubmit={handleEditSubmit} className="space-y-5">

              <div>
                <label className="block text-sm font-semibold mb-2">
                  Full Name
                </label>

                <input
                  type="text"
                  required
                  value={editForm.fullName}
                  onChange={(e) =>
                    setEditForm({
                      ...editForm,
                      fullName: e.target.value,
                    })
                  }
                  className="w-full rounded-lg border border-slate-300 px-4 py-3 outline-none focus:border-indigo-500"
                />
              </div>

              <div>
                <label className="block text-sm font-semibold mb-2">
                  Email Address
                </label>

                <input
                  type="email"
                  required
                  value={editForm.email}
                  onChange={(e) =>
                    setEditForm({
                      ...editForm,
                      email: e.target.value,
                    })
                  }
                  className="w-full rounded-lg border border-slate-300 px-4 py-3 outline-none focus:border-indigo-500"
                />
              </div>

              <div className="flex gap-3 pt-3">

                <button
                  type="button"
                  onClick={() => setEditingUser(null)}
                  className="flex-1 rounded-lg border border-slate-300 py-3 font-semibold text-slate-600"
                >
                  Cancel
                </button>

                <button
                  type="submit"
                  disabled={saving}
                  className="flex-1 flex items-center justify-center gap-2 rounded-lg bg-indigo-600 py-3 font-semibold text-white hover:bg-indigo-700 disabled:opacity-60"
                >
                  <Save size={17} />
                  {saving ? "Saving..." : "Save Changes"}
                </button>

              </div>

            </form>

          </div>

        </div>

      )}

    </div>
  );
}

function StatCard({ title, value, icon }) {
  return (
    <div className="rounded-2xl bg-white p-5 shadow-sm border border-slate-200">

      <div className="flex items-center justify-between">

        <div>
          <p className="text-sm text-slate-500">{title}</p>

          <h3 className="text-3xl font-bold text-slate-900 mt-2">
            {value}
          </h3>
        </div>

        <div className="rounded-xl bg-indigo-50 p-3 text-indigo-600">
          {icon}
        </div>

      </div>

    </div>
  );
}