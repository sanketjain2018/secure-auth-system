import { useState } from "react";
import { Link } from "react-router-dom";
import {
  ShieldCheck,
  User,
  Mail,
  Lock,
  Eye,
  EyeOff,
  ArrowRight,
  CheckCircle,
} from "lucide-react";

import { authService } from "../../services/authService";

export default function RegisterPage() {
  const [form, setForm] = useState({
    fullName: "",
    email: "",
    password: "",
    confirmPassword: "",
  });

  const [showPassword, setShowPassword] = useState(false);
  const [showConfirmPassword, setShowConfirmPassword] = useState(false);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");

  const handleChange = (e) => {
    setForm((previous) => ({
      ...previous,
      [e.target.name]: e.target.value,
    }));
  };

  const handleRegister = async (e) => {
    e.preventDefault();

    setError("");
    setSuccess("");

    if (form.password !== form.confirmPassword) {
      setError("Passwords do not match.");
      return;
    }

    if (form.password.length < 8) {
      setError("Password must contain at least 8 characters.");
      return;
    }

    setLoading(true);

    try {
      const response = await authService.register({
        fullName: form.fullName.trim(),
        email: form.email.trim(),
        password: form.password,
      });

      setSuccess(
        response?.message ||
          "Registration successful! Please check your email for verification."
      );

      setForm({
        fullName: "",
        email: "",
        password: "",
        confirmPassword: "",
      });
    } catch (err) {
      setError(
        err.response?.data?.message ||
          "Registration failed. Please check your details and try again."
      );
    } finally {
      setLoading(false);
    }
  };

  const handleGoogleRegister = () => {
    window.location.href =
      "https://secure-auth-system-migj.onrender.com/oauth2/authorization/google";
  };

  return (
    <div className="min-h-screen bg-slate-100 flex items-center justify-center p-4 sm:p-6">
      <div className="w-full max-w-6xl min-h-[700px] grid lg:grid-cols-2 bg-white rounded-3xl overflow-hidden shadow-2xl">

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
              <CheckCircle size={17} />
              Trusted account security
            </div>

            <h2 className="text-5xl font-bold leading-tight">
              Create your
              <br />
              secure account.
            </h2>

            <p className="text-indigo-100 mt-6 text-lg leading-8">
              Join SecureAuth and experience modern authentication,
              enhanced account protection and secure access management.
            </p>

            <div className="space-y-5 mt-10">
              {[
                "Advanced password protection",
                "Email verification",
                "Secure JWT authentication",
                "Google authentication support",
              ].map((item) => (
                <div key={item} className="flex items-center gap-3">
                  <CheckCircle size={20} className="text-indigo-300" />
                  <span className="text-indigo-100">{item}</span>
                </div>
              ))}
            </div>
          </div>

          <p className="text-sm text-indigo-200">
            © 2026 SecureAuth System. All rights reserved.
          </p>
        </div>

        {/* RIGHT REGISTRATION SECTION */}
        <div className="flex items-center justify-center px-6 py-12 sm:px-12 lg:px-16">
          <div className="w-full max-w-md">

            <div className="flex lg:hidden items-center gap-3 mb-8">
              <div className="bg-indigo-600 text-white p-3 rounded-xl">
                <ShieldCheck size={27} />
              </div>

              <span className="text-2xl font-bold text-slate-900">
                SecureAuth
              </span>
            </div>

            <div className="mb-7">
              <p className="text-sm font-semibold text-indigo-600 mb-3">
                GET STARTED
              </p>

              <h2 className="text-3xl sm:text-4xl font-bold text-slate-900">
                Create your account
              </h2>

              <p className="text-slate-500 mt-3">
                Fill in your details to create your secure account.
              </p>
            </div>

            {/* SUCCESS MESSAGE */}
            {success && (
              <div className="mb-5 p-3 bg-green-50 border border-green-200 text-green-700 rounded-xl text-sm">
                {success}
              </div>
            )}

            {/* ERROR MESSAGE */}
            {error && (
              <div className="mb-5 p-3 bg-red-50 border border-red-200 text-red-600 rounded-xl text-sm">
                {error}
              </div>
            )}

            <form onSubmit={handleRegister} className="space-y-5">

              {/* FULL NAME */}
              <div>
                <label className="block text-sm font-semibold text-slate-700 mb-2">
                  Full name
                </label>

                <div className="relative">
                  <User
                    size={19}
                    className="absolute left-4 top-1/2 -translate-y-1/2 text-slate-400"
                  />

                  <input
                    type="text"
                    name="fullName"
                    value={form.fullName}
                    onChange={handleChange}
                    placeholder="Enter your full name"
                    required
                    autoComplete="name"
                    className="w-full h-14 pl-12 pr-4 bg-slate-50 border border-slate-200 rounded-xl outline-none focus:bg-white focus:border-indigo-500 focus:ring-4 focus:ring-indigo-100 transition"
                  />
                </div>
              </div>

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
                    name="email"
                    value={form.email}
                    onChange={handleChange}
                    placeholder="name@example.com"
                    required
                    autoComplete="email"
                    className="w-full h-14 pl-12 pr-4 bg-slate-50 border border-slate-200 rounded-xl outline-none focus:bg-white focus:border-indigo-500 focus:ring-4 focus:ring-indigo-100 transition"
                  />
                </div>
              </div>

              {/* PASSWORD */}
              <div>
                <label className="block text-sm font-semibold text-slate-700 mb-2">
                  Password
                </label>

                <div className="relative">
                  <Lock
                    size={19}
                    className="absolute left-4 top-1/2 -translate-y-1/2 text-slate-400"
                  />

                  <input
                    type={showPassword ? "text" : "password"}
                    name="password"
                    value={form.password}
                    onChange={handleChange}
                    placeholder="Create a password"
                    required
                    autoComplete="new-password"
                    className="w-full h-14 pl-12 pr-12 bg-slate-50 border border-slate-200 rounded-xl outline-none focus:bg-white focus:border-indigo-500 focus:ring-4 focus:ring-indigo-100 transition"
                  />

                  <button
                    type="button"
                    onClick={() => setShowPassword(!showPassword)}
                    className="absolute right-4 top-1/2 -translate-y-1/2 text-slate-400 hover:text-indigo-600"
                    aria-label="Toggle password visibility"
                  >
                    {showPassword ? (
                      <EyeOff size={19} />
                    ) : (
                      <Eye size={19} />
                    )}
                  </button>
                </div>
              </div>

              {/* CONFIRM PASSWORD */}
              <div>
                <label className="block text-sm font-semibold text-slate-700 mb-2">
                  Confirm password
                </label>

                <div className="relative">
                  <Lock
                    size={19}
                    className="absolute left-4 top-1/2 -translate-y-1/2 text-slate-400"
                  />

                  <input
                    type={showConfirmPassword ? "text" : "password"}
                    name="confirmPassword"
                    value={form.confirmPassword}
                    onChange={handleChange}
                    placeholder="Confirm your password"
                    required
                    autoComplete="new-password"
                    className="w-full h-14 pl-12 pr-12 bg-slate-50 border border-slate-200 rounded-xl outline-none focus:bg-white focus:border-indigo-500 focus:ring-4 focus:ring-indigo-100 transition"
                  />

                  <button
                    type="button"
                    onClick={() =>
                      setShowConfirmPassword(!showConfirmPassword)
                    }
                    className="absolute right-4 top-1/2 -translate-y-1/2 text-slate-400 hover:text-indigo-600"
                    aria-label="Toggle confirm password visibility"
                  >
                    {showConfirmPassword ? (
                      <EyeOff size={19} />
                    ) : (
                      <Eye size={19} />
                    )}
                  </button>
                </div>
              </div>

              {/* TERMS */}
              <div className="flex items-start gap-3">
                <input
                  type="checkbox"
                  id="terms"
                  required
                  className="w-4 h-4 mt-1 accent-indigo-600"
                />

                <label htmlFor="terms" className="text-sm text-slate-500">
                  I agree to the terms of service and privacy policy.
                </label>
              </div>

              {/* REGISTER BUTTON */}
              <button
                type="submit"
                disabled={loading}
                className="w-full h-14 flex items-center justify-center gap-3 bg-indigo-600 hover:bg-indigo-700 disabled:opacity-60 text-white font-semibold rounded-xl shadow-lg shadow-indigo-200 transition-all"
              >
                {loading ? "Creating account..." : "Create account"}
                {!loading && <ArrowRight size={19} />}
              </button>
            </form>

            {/* DIVIDER */}
            <div className="flex items-center gap-4 my-6">
              <div className="flex-1 h-px bg-slate-200" />

              <span className="text-xs font-semibold text-slate-400">
                OR SIGN UP WITH
              </span>

              <div className="flex-1 h-px bg-slate-200" />
            </div>

            {/* GOOGLE REGISTER */}
            <button
              type="button"
              onClick={handleGoogleRegister}
              className="w-full h-14 flex items-center justify-center gap-3 border border-slate-200 rounded-xl text-slate-700 font-semibold hover:bg-slate-50 transition"
            >
              <span className="font-bold text-xl text-blue-600">G</span>
              Continue with Google
            </button>

            {/* LOGIN LINK */}
            <p className="text-center text-sm text-slate-500 mt-7">
              Already have an account?{" "}
              <Link
                to="/login"
                className="font-bold text-indigo-600 hover:text-indigo-800"
              >
                Sign in
              </Link>
            </p>

          </div>
        </div>
      </div>
    </div>
  );
}