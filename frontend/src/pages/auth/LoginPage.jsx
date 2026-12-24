
import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import {
  ShieldCheck,
  Mail,
  Lock,
  Eye,
  EyeOff,
  ArrowRight,
} from "lucide-react";

import { authService } from "../../services/authService";

export default function LoginPage() {
  const navigate = useNavigate();

  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [showPassword, setShowPassword] = useState(false);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  const handleLogin = async (e) => {
    e.preventDefault();

    setError("");
    setLoading(true);

    try {
      const response = await authService.login({
        email: email.trim(),
        password,
      });

      if (!response.accessToken || !response.refreshToken) {
        throw new Error("Authentication tokens were not returned by the server.");
      }

      if (!["USER", "ADMIN"].includes(response.role)) {
        throw new Error("Invalid account role received from the server.");
      }

      // Store authentication tokens
      sessionStorage.setItem("accessToken", response.accessToken);
      sessionStorage.setItem("refreshToken", response.refreshToken);

      // Store user information
      sessionStorage.setItem(
        "user",
        JSON.stringify({
          userId: response.userId,
          fullName: response.fullName,
          email: response.email,
          role: response.role,
        })
      );

      // Redirect according to user role
      if (response.role === "ADMIN") {
        navigate("/admin/dashboard", { replace: true });
      } else {
        navigate("/dashboard", { replace: true });
      }
    } catch (err) {
      sessionStorage.removeItem("accessToken");
      sessionStorage.removeItem("refreshToken");
      sessionStorage.removeItem("user");

      setError(
        err.response?.data?.message ||
          err.message ||
          "Login failed. Please check your credentials."
      );
    } finally {
      setLoading(false);
    }
  };

  const handleGoogleLogin = () => {
    window.location.href =
      "https://secure-auth-system-migj.onrender.com/oauth2/authorization/google";
  };

  return (
    <div className="min-h-screen bg-slate-100 flex items-center justify-center p-4 sm:p-6">
      <div className="w-full max-w-6xl min-h-[650px] grid lg:grid-cols-2 bg-white rounded-3xl overflow-hidden shadow-2xl">

        {/* LEFT BRAND SECTION */}
        <div className="hidden lg:flex flex-col justify-between bg-gradient-to-br from-indigo-700 via-indigo-800 to-slate-950 p-12 text-white">

          <div className="flex items-center gap-3">
            <div className="bg-white/15 p-3 rounded-xl">
              <ShieldCheck size={30} />
            </div>

            <div>
              <h1 className="text-2xl font-bold">SecureAuth</h1>
              <p className="text-xs text-indigo-200">
                AUTHENTICATION PLATFORM
              </p>
            </div>
          </div>

          <div className="max-w-md">
            <div className="inline-flex items-center gap-2 bg-white/10 px-4 py-2 rounded-full text-sm mb-7">
              <ShieldCheck size={17} />
              Enterprise-grade security
            </div>

            <h2 className="text-5xl font-bold leading-tight">
              Your security.
              <br />
              Our priority.
            </h2>

            <p className="text-indigo-100 mt-6 text-lg leading-8">
              Experience secure and seamless authentication with advanced
              account protection and intelligent access management.
            </p>

            <div className="grid grid-cols-2 gap-4 mt-10">
              <div className="bg-white/10 rounded-2xl p-5">
                <h3 className="text-2xl font-bold">256-bit</h3>
                <p className="text-sm text-indigo-200 mt-1">
                  Secure encryption
                </p>
              </div>

              <div className="bg-white/10 rounded-2xl p-5">
                <h3 className="text-2xl font-bold">24/7</h3>
                <p className="text-sm text-indigo-200 mt-1">
                  Account protection
                </p>
              </div>
            </div>
          </div>

          <p className="text-sm text-indigo-200">
            © 2026 SecureAuth System. All rights reserved.
          </p>
        </div>

        {/* RIGHT LOGIN SECTION */}
        <div className="flex items-center justify-center px-6 py-12 sm:px-12 lg:px-16">
          <div className="w-full max-w-md">

            {/* MOBILE BRAND */}
            <div className="flex lg:hidden items-center gap-3 mb-10">
              <div className="bg-indigo-600 text-white p-3 rounded-xl">
                <ShieldCheck size={27} />
              </div>

              <span className="text-2xl font-bold text-slate-900">
                SecureAuth
              </span>
            </div>

            {/* HEADING */}
            <div className="mb-9">
              <p className="text-sm font-semibold text-indigo-600 mb-3">
                WELCOME BACK
              </p>

              <h2 className="text-3xl sm:text-4xl font-bold text-slate-900">
                Sign in to your account
              </h2>

              <p className="text-slate-500 mt-3">
                Enter your credentials to continue.
              </p>
            </div>

            {/* ERROR MESSAGE */}
            {error && (
              <div
                role="alert"
                className="mb-5 p-3 bg-red-50 border border-red-200 text-red-600 rounded-xl text-sm"
              >
                {error}
              </div>
            )}

            {/* LOGIN FORM */}
            <form onSubmit={handleLogin} className="space-y-6">

              {/* EMAIL */}
              <div>
                <label className="block text-sm font-semibold text-slate-700 mb-2">
                  Email address
                </label>

                <div className="relative">
                  <Mail
                    size={19}
                    className="absolute left-4 top-1/2 -translate-y-1/2 text-slate-400"
                  />

                  <input
                    type="email"
                    value={email}
                    onChange={(e) => setEmail(e.target.value)}
                    placeholder="name@example.com"
                    required
                    autoComplete="email"
                    className="w-full h-14 pl-12 pr-4 bg-slate-50 border border-slate-200 rounded-xl outline-none focus:bg-white focus:border-indigo-500 focus:ring-4 focus:ring-indigo-100 transition"
                  />
                </div>
              </div>

              {/* PASSWORD */}
              <div>
                <div className="flex items-center justify-between mb-2">
                  <label className="text-sm font-semibold text-slate-700">
                    Password
                  </label>

                  <Link
                    to="/forgot-password"
                    className="text-sm font-semibold text-indigo-600 hover:text-indigo-800"
                  >
                    Forgot password?
                  </Link>
                </div>

                <div className="relative">
                  <Lock
                    size={19}
                    className="absolute left-4 top-1/2 -translate-y-1/2 text-slate-400"
                  />

                  <input
                    type={showPassword ? "text" : "password"}
                    value={password}
                    onChange={(e) => setPassword(e.target.value)}
                    placeholder="Enter your password"
                    required
                    autoComplete="current-password"
                    className="w-full h-14 pl-12 pr-12 bg-slate-50 border border-slate-200 rounded-xl outline-none focus:bg-white focus:border-indigo-500 focus:ring-4 focus:ring-indigo-100 transition"
                  />

                  <button
                    type="button"
                    onClick={() => setShowPassword(!showPassword)}
                    className="absolute right-4 top-1/2 -translate-y-1/2 text-slate-400 hover:text-indigo-600"
                    aria-label={
                      showPassword ? "Hide password" : "Show password"
                    }
                  >
                    {showPassword ? (
                      <EyeOff size={20} />
                    ) : (
                      <Eye size={20} />
                    )}
                  </button>
                </div>
              </div>

              {/* REMEMBER ME */}
              <div className="flex items-center gap-3">
                <input
                  type="checkbox"
                  id="remember"
                  className="w-4 h-4 accent-indigo-600"
                />

                <label htmlFor="remember" className="text-sm text-slate-600">
                  Remember me
                </label>
              </div>

              {/* LOGIN BUTTON */}
              <button
                type="submit"
                disabled={loading}
                className="w-full h-14 flex items-center justify-center gap-3 bg-indigo-600 hover:bg-indigo-700 disabled:opacity-60 text-white font-semibold rounded-xl shadow-lg shadow-indigo-200 transition-all"
              >
                {loading ? "Signing in..." : "Sign in"}
                {!loading && <ArrowRight size={19} />}
              </button>
            </form>

            {/* DIVIDER */}
            <div className="flex items-center gap-4 my-7">
              <div className="flex-1 h-px bg-slate-200" />

              <span className="text-xs font-semibold text-slate-400">
                OR CONTINUE WITH
              </span>

              <div className="flex-1 h-px bg-slate-200" />
            </div>

            {/* GOOGLE LOGIN */}
            <button
              type="button"
              onClick={handleGoogleLogin}
              className="w-full h-14 flex items-center justify-center gap-3 border border-slate-200 rounded-xl text-slate-700 font-semibold hover:bg-slate-50 transition"
            >
              <span className="font-bold text-xl text-blue-600">G</span>
              Continue with Google
            </button>

            {/* RESEND VERIFICATION */}
            <p className="text-center text-sm text-slate-500 mt-5">
              Didn't receive your verification email?{" "}
              <Link
                to="/resend-verification"
                className="font-semibold text-indigo-600 hover:text-indigo-800"
              >
                Resend verification
              </Link>
            </p>

            {/* REGISTER LINK */}
            <p className="text-center text-sm text-slate-500 mt-8">
              Don't have an account?{" "}
              <Link
                to="/register"
                className="font-bold text-indigo-600 hover:text-indigo-800"
              >
                Create an account
              </Link>
            </p>

            {/* SECURITY FOOTER */}
            <div className="flex items-center justify-center gap-2 mt-8 text-xs text-slate-400">
              <ShieldCheck size={15} />
              Your information is protected and encrypted.
            </div>

          </div>
        </div>
      </div>
    </div>
  );
}
