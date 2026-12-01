import { useEffect, useRef } from "react";
import { cn } from "@/lib/cn";

/** 6 separate boxes: auto-advance, backspace goes back, paste fills all. */
export function OtpInput({ value, onChange, length = 6, error, disabled, onComplete }) {
  const refs = useRef([]);
  const digits = Array.from({ length }, (_, i) => value[i] ?? "");
  useEffect(() => {
    refs.current[0]?.focus();
  }, []);
  const setAt = (i, d) => {
    const arr = [...digits];
    arr[i] = d;
    const next = arr.join("").slice(0, length);
    onChange(next);
    if (next.length === length && !next.includes("") && /^\d+$/.test(next)) onComplete?.(next);
  };
  const handleChange = (i, raw) => {
    const d = raw.replace(/\D/g, "");
    if (!d) return;
    if (d.length > 1) {
      fill(d, i);
      return;
    }
    setAt(i, d);
    if (i < length - 1) refs.current[i + 1]?.focus();
  };
  const fill = (text, start = 0) => {
    const clean = text.replace(/\D/g, "");
    if (!clean) return;
    const arr = [...digits];
    for (let k = 0; k < clean.length && start + k < length; k++) arr[start + k] = clean[k];
    const next = arr.join("");
    onChange(next);
    const last = Math.min(start + clean.length, length - 1);
    refs.current[last]?.focus();
    if (next.length === length && /^\d+$/.test(next)) onComplete?.(next);
  };
  const handleKey = (i, e) => {
    if (e.key === "Backspace") {
      e.preventDefault();
      if (digits[i]) {
        setAt(i, "");
      } else if (i > 0) {
        refs.current[i - 1]?.focus();
        const arr = [...digits];
        arr[i - 1] = "";
        onChange(arr.join(""));
      }
    } else if (e.key === "ArrowLeft" && i > 0) {
      refs.current[i - 1]?.focus();
    } else if (e.key === "ArrowRight" && i < length - 1) {
      refs.current[i + 1]?.focus();
    }
  };
  const handlePaste = (e) => {
    e.preventDefault();
    fill(e.clipboardData.getData("text"), 0);
  };
  return (
    <div className="flex justify-between gap-2" role="group" aria-label="OTP">
      {digits.map((d, i) => (
        <input
          key={i}
          ref={(el) => {
            refs.current[i] = el;
          }}
          value={d}
          disabled={disabled}
          inputMode="numeric"
          autoComplete={i === 0 ? "one-time-code" : "off"}
          maxLength={length}
          aria-label={`OTP digit ${i + 1}`}
          onChange={(e) => handleChange(i, e.target.value)}
          onKeyDown={(e) => handleKey(i, e)}
          onPaste={handlePaste}
          onFocus={(e) => e.target.select()}
          className={cn(
            "h-12 w-full min-w-0 rounded-xl border-2 bg-white text-center text-xl font-bold text-slate-900 transition-colors focus:outline-none sm:h-14",
            error
              ? "border-red-400 focus:border-red-500"
              : d
                ? "border-brand-400 focus:border-brand-600"
                : "border-slate-200 focus:border-brand-500",
          )}
        />
      ))}
    </div>
  );
}
