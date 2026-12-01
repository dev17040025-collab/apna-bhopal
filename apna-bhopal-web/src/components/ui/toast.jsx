import { useEffect, useState } from "react";
import { CheckCircle2, Info, XCircle } from "lucide-react";
import { cn } from "@/lib/cn";

let nextId = 1;

let items = [];

const listeners = new Set();

function push(kind, text) {
  const t = { id: nextId++, kind, text };
  items = [...items, t].slice(-4);
  listeners.forEach((l) => l(items));
  window.setTimeout(
    () => {
      items = items.filter((x) => x.id !== t.id);
      listeners.forEach((l) => l(items));
    },
    kind === "error" ? 5000 : 3200,
  );
}

/** toast.success("Saved") anywhere, no hook needed. */
export const toast = {
  success: (t) => push("success", t),
  error: (t) => push("error", t),
  info: (t) => push("info", t),
};

const ICON = { success: CheckCircle2, error: XCircle, info: Info };

const STYLE = {
  success: "border-emerald-200 text-emerald-800",
  error: "border-red-200 text-red-800",
  info: "border-brand-200 text-brand-800",
};

export function Toaster() {
  const [list, setList] = useState(items);
  useEffect(() => {
    listeners.add(setList);
    return () => {
      listeners.delete(setList);
    };
  }, []);
  return (
    <div className="pointer-events-none fixed inset-x-0 bottom-4 z-[100] flex flex-col items-center gap-2 px-4 sm:bottom-6">
      {list.map((t) => {
        const Icon = ICON[t.kind];
        return (
          <div
            key={t.id}
            role="status"
            className={cn(
              "pointer-events-auto flex w-full max-w-sm animate-[toast-in_.2s_ease-out] items-start gap-2 rounded-xl border bg-white px-4 py-3 text-sm font-medium shadow-lg",
              STYLE[t.kind],
            )}
          >
            <Icon className="mt-0.5 size-4 shrink-0" />
            <span>{t.text}</span>
          </div>
        );
      })}
    </div>
  );
}
