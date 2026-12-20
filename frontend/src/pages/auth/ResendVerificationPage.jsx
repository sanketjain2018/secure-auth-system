import { useState } from "react";
import { Link } from "react-router-dom";
import {
  ShieldCheck,
  Mail,
  ArrowRight,
  CheckCircle,
  AlertCircle,
  LoaderCircle,
  RefreshCw,
} from "lucide-react";

import { authService } from "../../services/authService";

export default function ResendVerificationPage() {
  const [email, setEmail] = useState("");
  const [loading, setLoading] = useState(false);
  const [success, setSuccess] = useState("");
  const [error, setError] = useState("");

  const handleSubmit = async (e) => {
    e.preventDefault();

    setLoading(true);
    setSuccess("");
    setError("");

    try {
      const response = await authService.resendVerification(
        email.trim()
      );

      setSuccess(
        response?.message ||
          "If your account requires verification, a verification email has been sent."
      );
    } catch (err) {
      setError(
        err.response?.data?.message ||
          "Unable to process your request. Please try again later."
      );
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="min-h-screen bg-slate-100 flex items-center justify-center p-4 sm:p-6">

      <div className="w-full max-w-6xl min-h-[620px] grid lg:grid-cols-2 bg-white rounded-3xl overflow-hidden shadow-2xl">

        {/* LEFT BRAND SECTION */}
        <div className="hidden lg:flex flex-col justify-between bg-gradient-to-br from-indigo-700 via-indigo-800 to-slate-950 p-12 text-white">

          <div className="flex items-center gap-3">
            <div className="bg-white/15 p-3 rounded-xl">
              <ShieldCheck size={30} />
            </div>

            <div>
              <h1 className="text-2xl font-bold">
                SecureAuth
              </h1>

              <p className="text-xs text-indigo-200">
                AUTHENTICATION PLATFORM
              </p>
            </div>
          </div>

          <div className="max-w-md">

            <div className="bg-white/10 w-fit p-5 rounded-2xl mb-8">
              <Mail size={45} />
            </div>

            <h2 className="text-5xl font-bold leading-tight">
              Verify your
              <br />
              identity.
            </h2>

            <p className="text-indigo-100 mt-6 text-lg leading-8">
              Email verification protects your account and
              ensures that you have access to your registered
              email address.
            </p>

            <div className="space-y-5 mt-10">

              {[
                "Secure account activation",
                "Verified email ownership",
                "Enhanced account protection",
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

        {/* RIGHT FORM SECTION */}
        <div className="flex items-center justify-center px-6 py-12 sm:px-12 lg:px-16">

          <div className="w-full max-w-md">

            {/* MOBILE LOGO */}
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

              <div className="bg-indigo-50 w-fit p-4 rounded-2xl mb-6">
                <RefreshCw size={28} className="text-indigo-600" />
              </div>

              <p className="text-sm font-semibold text-indigo-600 mb-3">
                EMAIL VERIFICATION
              </p>

              <h2 className="text-3xl sm:text-4xl font-bold text-slate-900">
                Resend verification email
              </h2>

              <p className="text-slate-500 mt-3 leading-7">
                Enter your registered email address.
                We'll help you request a new verification email.
              </p>

            </div>

            {/* SUCCESS MESSAGE */}
            {success && (
              <div className="mb-6 flex items-start gap-3 p-4 bg-green-50 border border-green-200 rounded-xl">

                <CheckCircle
                  size={21}
                  className="text-green-600 mt-0.5 shrink-0"
                />

                <p className="text-sm text-green-700 leading-6">
                  {success}
                </p>

              </div>
            )}

            {/* ERROR MESSAGE */}
            {error && (
              <div className="mb-6 flex items-start gap-3 p-4 bg-red-50 border border-red-200 rounded-xl">

                <AlertCircle
                  size={21}
                  className="text-red-600 mt-0.5 shrink-0"
                />

                <p className="text-sm text-red-700 leading-6">
                  {error}
                </p>

              </div>
            )}

            {/* FORM */}
            <form onSubmit={handleSubmit} className="space-y-6">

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
                    onChange={(e) => {
                      setEmail(e.target.value);
                      setSuccess("");
                      setError("");
                    }}
                    placeholder="name@example.com"
                    required
                    autoComplete="email"
                    className="w-full h-14 pl-12 pr-4 bg-slate-50 border border-slate-200 rounded-xl outline-none focus:bg-white focus:border-indigo-500 focus:ring-4 focus:ring-indigo-100 transition"
                  />

                </div>

              </div>

              {/* SUBMIT BUTTON */}
              <button
                type="submit"
                disabled={loading}
                className="w-full h-14 flex items-center justify-center gap-3 bg-indigo-600 hover:bg-indigo-700 disabled:opacity-60 disabled:cursor-not-allowed text-white font-semibold rounded-xl shadow-lg shadow-indigo-200 transition-all"
              >

                {loading ? (
                  <>
                    <LoaderCircle size={20} className="animate-spin" />
                    Sending...
                  </>
                ) : (
                  <>
                    Resend verification email
                    <ArrowRight size={19} />
                  </>
                )}

              </button>

            </form>

            {/* LOGIN LINK */}
            <div className="text-center mt-9">

              <p className="text-sm text-slate-500">
                Already verified your email?
              </p>

              <Link
                to="/login"
                className="inline-flex items-center gap-2 mt-3 font-bold text-indigo-600 hover:text-indigo-800"
              >
                Back to Login
                <ArrowRight size={17} />
              </Link>

            </div>

            {/* REGISTER LINK */}
            <p className="text-center text-sm text-slate-400 mt-6">
              Don't have an account?{" "}
              <Link
                to="/register"
                className="font-semibold text-indigo-600 hover:text-indigo-800"
              >
                Create account
              </Link>
            </p>

            {/* FOOTER */}
            <div className="flex items-center justify-center gap-2 mt-9 text-xs text-slate-400">
              <ShieldCheck size={15} />
              Your information is protected and encrypted.
            </div>

          </div>

        </div>

      </div>

    </div>
  );
}