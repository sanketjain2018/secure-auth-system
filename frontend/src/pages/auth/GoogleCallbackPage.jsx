import { useEffect, useRef, useState } from "react";
import { useNavigate, useSearchParams } from "react-router-dom";
import { authService } from "../../services/authService";

export default function GoogleCallbackPage() {
  const [searchParams] = useSearchParams();
  const navigate = useNavigate();
  const started = useRef(false);

  const [error, setError] = useState("");

  useEffect(() => {
    if (started.current) return;
    started.current = true;

    const exchangeCode = async () => {
      const code = searchParams.get("code");

      if (!code) {
        setError("Google login code was not received.");
        return;
      }

      try {
        const response = await authService.exchangeGoogleCode(code);

        if (!response.accessToken || !response.refreshToken) {
          throw new Error("Authentication tokens were not received.");
        }

        if (!["USER", "ADMIN"].includes(response.role)) {
          throw new Error("Invalid account role.");
        }

        sessionStorage.setItem("accessToken", response.accessToken);
        sessionStorage.setItem("refreshToken", response.refreshToken);

        sessionStorage.setItem(
          "user",
          JSON.stringify({
            userId: response.userId,
            fullName: response.fullName,
            email: response.email,
            role: response.role,
          })
        );

        navigate(
          response.role === "ADMIN"
            ? "/admin/dashboard"
            : "/dashboard",
          { replace: true }
        );
      } catch (err) {
        sessionStorage.clear();

        setError(
          err.response?.data?.message ||
            err.message ||
            "Google authentication failed."
        );
      }
    };

    exchangeCode();
  }, [searchParams, navigate]);

  return (
    <div className="min-h-screen flex items-center justify-center bg-slate-100 p-4">
      <div className="w-full max-w-md rounded-2xl bg-white p-8 shadow-xl text-center">
        {error ? (
          <>
            <h2 className="text-2xl font-bold text-red-600">
              Google Login Failed
            </h2>

            <p className="mt-3 text-slate-600">{error}</p>

            <button
              onClick={() => navigate("/login", { replace: true })}
              className="mt-6 rounded-lg bg-indigo-600 px-6 py-3 font-semibold text-white hover:bg-indigo-700"
            >
              Back to Login
            </button>
          </>
        ) : (
          <>
            <div className="mx-auto mb-5 h-12 w-12 animate-spin rounded-full border-4 border-indigo-200 border-t-indigo-600" />

            <h2 className="text-xl font-bold text-slate-800">
              Completing Google Login
            </h2>

            <p className="mt-2 text-slate-500">
              Please wait while we authenticate your account...
            </p>
          </>
        )}
      </div>
    </div>
  );
}