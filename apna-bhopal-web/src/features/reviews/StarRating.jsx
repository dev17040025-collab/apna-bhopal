import { useState } from "react";
import { Star } from "lucide-react";
import { cn } from "@/lib/cn";

/** Read-only stars (supports halves visually by rounding). */
export function Stars({ value, size = "sm" }) {
  const s = size === "md" ? "size-5" : "size-4";
  const rounded = Math.round(value);
  return (
    <span className="inline-flex items-center gap-0.5" aria-label={`${value.toFixed(1)} out of 5`}>
      {[1, 2, 3, 4, 5].map((i) => (
        <Star
          key={i}
          className={cn(s, i <= rounded ? "fill-amber-400 text-amber-400" : "fill-slate-200 text-slate-200")}
        />
      ))}
    </span>
  );
}

/** Clickable 1-5 star picker. */
export function StarPicker({ value, onChange }) {
  const [hover, setHover] = useState(0);
  const labels = ["", "Bekaar", "Theek nahi", "Theek hai", "Achha", "Bahut badhiya"];
  const shown = hover || value;
  return (
    <div className="flex items-center gap-3">
      <div className="flex gap-1" onMouseLeave={() => setHover(0)}>
        {[1, 2, 3, 4, 5].map((i) => (
          <button
            key={i}
            type="button"
            aria-label={`${i} star`}
            onMouseEnter={() => setHover(i)}
            onClick={() => onChange(i)}
            className="rounded p-0.5 transition-transform hover:scale-110"
          >
            <Star
              className={cn("size-8", i <= shown ? "fill-amber-400 text-amber-400" : "fill-slate-200 text-slate-200")}
            />
          </button>
        ))}
      </div>
      <span className="text-sm font-semibold text-slate-600">{labels[shown]}</span>
    </div>
  );
}
