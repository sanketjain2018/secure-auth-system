import { useEffect, useRef, useState } from "react";
import { Link, useSearchParams } from "react-router-dom";
import {
  ShieldCheck,
  CheckCircle,
  XCircle,
  LoaderCircle,
  ArrowRight,
  MailCheck,
} from "lucide-react";

import { authService } from "../../services/authService";

export default function VerifyEmailPage() {
  const [searchParams] = useSearchParams();

  const [status, setStatus] = useState("loading");
  const [message, setMessage] = useState("");

  const verificationStarted = useRef(false);

  useEffect(() => {
    const verifyEmail = async () => {
      if (verificationStarted.current) return;

      verificationStarted.current = true;

      const token = searchParams.get("token");

      if (!token) {
        setStatus("error");
        setMessage("Verification token is missing.");
        return;
      }

      try {
        const response = await authService.verifyEmail(token);

        setStatus("success");
        setMessage(
          response?.message || "Your email has been verified successfully."
        );
      } catch (error) {
        setStatus("error");

        setMessage(
          error.response?.data?.message ||
            "Verification failed. Your link may be invalid or expired."
        );
      }
    };

    verifyEmail();
  }, [searchParams]);

  return (
    <div className="min-h-screen bg-slate-100 flex items-center justify-center p-5">

      <div className="w-full max-w-md bg-white rounded-3xl shadow-xl p-8 sm:p-10 text-center">

        {/* LOGO */}
        <div className="flex items-center justify-center gap-3 mb-10">
          <div className="bg-indigo-600 text-white p-3 rounded-xl">
            <ShieldCheck size={28} />
          </div>

          <h1 className="text-2xl font-bold text-slate-900">
            SecureAuth
          </h1>
        </div>

        {/* LOADING */}
        {status === "loading" && (
          <>
            <div className="flex justify-center mb-6">
              <div className="bg-indigo-50 p-5 rounded-full">
                <LoaderCircle
                  size={45}
                  className="text-indigo-600 animate-spin"
                />
              </div>
            </div>

            <h2 className="text-2xl font-bold text-slate-900">
              Verifying your email
            </h2>

            <p className="text-slate-500 mt-3">
              Please wait while we verify your email address.
            </p>
          </>
        )}

        {/* SUCCESS */}
        {status === "success" && (
          <>
            <div className="flex justify-center mb-6">
              <div className="bg-green-50 p-5 rounded-full">
                <CheckCircle size={45} className="text-green-600" />
              </div>
            </div>

            <h2 className="text-2xl font-bold text-slate-900">
              Email verified!
            </h2>

            <p className="text-slate-500 mt-3 leading-7">
              {message}
            </p>

            <div className="bg-green-50 border border-green-200 rounded-xl p-4 mt-6">
              <div className="flex items-center justify-center gap-2 text-green-700 text-sm font-medium">
                <MailCheck size={19} />
                Your account email is verified.
              </div>
            </div>

            <Link
              to="/login"
              className="mt-8 w-full h-13 flex items-center justify-center gap-2 bg-indigo-600 hover:bg-indigo-700 text-white font-semibold rounded-xl transition"
            >
              Continue to Login
              <ArrowRight size={18} />
            </Link>
          </>
        )}

        {/* ERROR */}
        {status === "error" && (
          <>
            <div className="flex justify-center mb-6">
              <div className="bg-red-50 p-5 rounded-full">
                <XCircle size={45} className="text-red-600" />
              </div>
            </div>

            <h2 className="text-2xl font-bold text-slate-900">
              Verification failed
            </h2>

            <p className="text-slate-500 mt-3 leading-7">
              {message}
            </p>

            <Link
              to="/resend-verification"
              className="mt-8 w-full h-13 flex items-center justify-center gap-2 bg-indigo-600 hover:bg-indigo-700 text-white font-semibold rounded-xl transition"
            >
              Resend verification email
              <ArrowRight size={18} />
            </Link>

            <Link
              to="/login"
              className="inline-block mt-5 text-sm font-semibold text-indigo-600 hover:text-indigo-800"
            >
              Back to Login
            </Link>
          </>
        )}

        {/* FOOTER */}
        <div className="mt-10 pt-6 border-t border-slate-100">
          <p className="text-xs text-slate-400">
            © 2026 SecureAuth System. All rights reserved.
          </p>
        </div>

      </div>
    </div>
  );
}