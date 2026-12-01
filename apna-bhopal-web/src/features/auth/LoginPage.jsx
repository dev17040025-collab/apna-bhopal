import { useState } from "react";
import { Link, useNavigate, useSearchParams } from "react-router-dom";
import { useMutation } from "@tanstack/react-query";
import { ArrowLeft, Mail, ShieldCheck, Store, User } from "lucide-react";
import { authApi } from "./authApi";
import { authStore, homeFor } from "./authStore";
import { OtpInput } from "./OtpInput";
import { useCountdown } from "./useCountdown";
import { Button } from "@/components/ui/Button";
import { Field, TextInput } from "@/components/ui/Field";
import { toast } from "@/components/ui/toast";
import { errorMessage } from "@/lib/api";
import { EMAIL_RE, MOBILE_RE } from "@/lib/format";
import { cn } from "@/lib/cn";

const PORTALS = {
  CLIENT: {
    title: "Customer Login",
    sub: "Review likhne ke liye apne email se login karein.",
    Icon: User,
    tab: "Customer",
  },
  OWNER: {
    title: "Owner Login",
    sub: "Apni business add ya manage karne ke liye login karein.",
    Icon: Store,
    tab: "Owner",
  },
  ADMIN: { title: "Admin Login", sub: "Sirf registered admins ke liye.", Icon: ShieldCheck, tab: "Admin" },
};

const RESEND_SECONDS = 60;

function parseRole(v) {
  return v === "OWNER" || v === "ADMIN" ? v : "CLIENT";
}

export function LoginPage() {
  const [params, setParams] = useSearchParams();
  const navigate = useNavigate();
  const role = parseRole(params.get("role"));
  const next = params.get("next");
  const [step, setStep] = useState("id");
  const [loginId, setLoginId] = useState("");
  const [idError, setIdError] = useState("");
  const [otp, setOtp] = useState("");
  const [otpError, setOtpError] = useState("");
  const [name, setName] = useState("");
  const countdown = useCountdown(RESEND_SECONDS);
  const isEmail = EMAIL_RE.test(loginId.trim());
  const send = useMutation({
    mutationFn: async (id) => {
      await authApi.checkLogin(id, role);
      await authApi.sendOtp(id, role);
    },
    onSuccess: () => {
      setStep("otp");
      setOtp("");
      setOtpError("");
      countdown.restart();
      toast.success(isEmail ? "OTP aapke email par bhej diya" : "OTP bhej diya");
    },
    onError: (e) => setIdError(errorMessage(e)),
  });
  const verify = useMutation({
    mutationFn: (code) => authApi.verifyOtp(loginId.trim(), code, role, name.trim()),
    onSuccess: (res) => {
      authStore.set(res.token, res.user);
      toast.success(`Welcome${res.user.name ? ", " + res.user.name : ""}!`);
      navigate(next && next.startsWith("/") ? next : homeFor(res.user.role), { replace: true });
    },
    onError: (e) => setOtpError(errorMessage(e)),
  });
  const submitId = (e) => {
    e.preventDefault();
    const v = loginId.trim();
    if (!EMAIL_RE.test(v) && !MOBILE_RE.test(v)) {
      setIdError("Sahi email address likhein (ya 10 digit mobile)");
      return;
    }
    setIdError("");
    send.mutate(v);
  };
  const submitOtp = (code = otp) => {
    if (!/^\d{6}$/.test(code)) {
      setOtpError("6 digit ka OTP daalein");
      return;
    }
    setOtpError("");
    verify.mutate(code);
  };
  const switchRole = (r) => {
    const p = new URLSearchParams(params);
    p.set("role", r);
    setParams(p, { replace: true });
    setStep("id");
    setIdError("");
  };
  const portal = PORTALS[role];
  return (
    <div className="relative overflow-hidden">
      <div className="absolute inset-0 -z-10 bg-gradient-to-br from-brand-900 via-brand-700 to-brand-500" />
      <div className="absolute -right-24 -top-24 -z-10 size-96 rounded-full bg-accent-500/30 blur-3xl" />
      <div className="container-page flex min-h-[calc(100dvh-4rem)] items-center justify-center py-10">
        <div className="w-full max-w-md rounded-3xl bg-white p-6 shadow-2xl sm:p-8">
          {step === "id" ? (
            <>
              <div className="mb-6 grid grid-cols-3 gap-1 rounded-xl bg-slate-100 p-1">
                {Object.keys(PORTALS).map((r) => {
                  const P = PORTALS[r];
                  return (
                    <button
                      key={r}
                      type="button"
                      onClick={() => switchRole(r)}
                      className={cn(
                        "flex items-center justify-center gap-1.5 rounded-lg py-2 text-xs font-semibold transition-all sm:text-sm",
                        role === r ? "bg-white text-brand-700 shadow-sm" : "text-slate-500 hover:text-slate-800",
                      )}
                    >
                      <P.Icon className="size-4" /> {P.tab}
                    </button>
                  );
                })}
              </div>

              <h1 className="text-2xl font-extrabold text-slate-900">{portal.title}</h1>
              <p className="mt-1 text-sm text-slate-500">{portal.sub}</p>

              <form onSubmit={submitId} className="mt-6 space-y-4" noValidate>
                <Field
                  label="Email"
                  required
                  error={idError}
                  hint="OTP isi email par aayega. Mobile number bhi chalega."
                >
                  <div className="relative">
                    <Mail className="pointer-events-none absolute left-3 top-1/2 size-4 -translate-y-1/2 text-slate-400" />
                    <TextInput
                      autoFocus
                      type="text"
                      inputMode="email"
                      autoComplete="email"
                      maxLength={120}
                      placeholder="aapka@gmail.com"
                      value={loginId}
                      error={idError}
                      className="pl-9"
                      onChange={(e) => setLoginId(e.target.value)}
                    />
                  </div>
                </Field>
                <Button type="submit" block size="lg" loading={send.isPending}>
                  OTP Bhejein
                </Button>
              </form>
              {role !== "ADMIN" && (
                <p className="mt-5 text-center text-xs text-slate-500">
                  Pehli baar? Bas email daalein, account apne aap ban jayega.
                </p>
              )}
            </>
          ) : (
            <>
              <button
                type="button"
                onClick={() => setStep("id")}
                className="mb-4 flex items-center gap-1 text-sm font-semibold text-brand-700 hover:underline"
              >
                <ArrowLeft className="size-4" /> {isEmail ? "Email" : "Number"} badlein
              </button>
              <h1 className="text-2xl font-extrabold text-slate-900">OTP daalein</h1>
              <p className="mt-1 text-sm text-slate-500">
                <b className="text-slate-800">{loginId.trim()}</b> par 6 digit ka OTP bheja gaya hai.
                {isEmail && " Inbox ke saath Spam folder bhi check karein."}
              </p>

              <div className="mt-6">
                <OtpInput
                  value={otp}
                  onChange={setOtp}
                  error={!!otpError}
                  disabled={verify.isPending}
                  onComplete={(c) => submitOtp(c)}
                />
                {otpError && <p className="mt-2 text-sm font-medium text-red-600">{otpError}</p>}
              </div>

              <Field label="Aapka naam (optional)" className="mt-5">
                <TextInput maxLength={60} placeholder="Naam" value={name} onChange={(e) => setName(e.target.value)} />
              </Field>

              <Button block size="lg" className="mt-5" loading={verify.isPending} onClick={() => submitOtp()}>
                Login
              </Button>

              <p className="mt-4 text-center text-sm text-slate-500">
                OTP nahi aaya?{" "}
                {countdown.done ? (
                  <button
                    type="button"
                    className="font-semibold text-brand-700 hover:underline disabled:opacity-50"
                    disabled={send.isPending}
                    onClick={() => send.mutate(loginId.trim())}
                  >
                    Dobara bhejein
                  </button>
                ) : (
                  <span className="font-medium tabular-nums">{countdown.left}s mein dobara bhej sakte hain</span>
                )}
              </p>
            </>
          )}
          <p className="mt-6 border-t border-slate-100 pt-4 text-center text-xs text-slate-400">
            Login karke aap hamari{" "}
            <Link to="/about" className="underline">
              terms
            </Link>{" "}
            se sehmat hain.
          </p>
        </div>
      </div>
    </div>
  );
}
