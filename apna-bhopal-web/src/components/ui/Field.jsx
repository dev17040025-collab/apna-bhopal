import { forwardRef } from "react";
import { cn } from "@/lib/cn";

const control =
  "w-full rounded-lg border bg-white px-3 py-2.5 text-sm text-slate-900 placeholder:text-slate-400 transition-colors focus:outline-none focus:ring-2 focus:ring-brand-500/30 disabled:bg-slate-50";

function ring(error) {
  return error ? "border-red-400 focus:border-red-500" : "border-slate-300 focus:border-brand-500";
}

/** Label + control + hint/error text. */
export function Field({ label, required, hint, error, children, className }) {
  return (
    <label className={cn("block", className)}>
      {label && (
        <span className="mb-1.5 block text-sm font-semibold text-slate-700">
          {label} {required && <span className="text-red-500">*</span>}
        </span>
      )}
      {children}
      {error ? (
        <span className="mt-1 block text-xs font-medium text-red-600">{error}</span>
      ) : hint ? (
        <span className="mt-1 block text-xs text-slate-500">{hint}</span>
      ) : null}
    </label>
  );
}

export const TextInput = forwardRef(function TextInput({ className, error, ...rest }, ref) {
  return <input ref={ref} className={cn(control, ring(error), className)} {...rest} />;
});

export const TextArea = forwardRef(function TextArea({ className, error, ...rest }, ref) {
  return <textarea ref={ref} className={cn(control, ring(error), "min-h-28 resize-y", className)} {...rest} />;
});

export const Select = forwardRef(function Select({ className, error, children, ...rest }, ref) {
  return (
    <select ref={ref} className={cn(control, ring(error), "pr-8", className)} {...rest}>
      {children}
    </select>
  );
});
