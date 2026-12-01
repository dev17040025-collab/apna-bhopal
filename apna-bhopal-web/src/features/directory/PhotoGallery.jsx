import { useState } from "react";
import { ChevronLeft, ChevronRight, Store } from "lucide-react";
import { cn } from "@/lib/cn";

export function PhotoGallery({ photos, name }) {
  const [i, setI] = useState(0);
  if (photos.length === 0) {
    return (
      <div className="flex aspect-[16/9] items-center justify-center rounded-2xl bg-gradient-to-br from-brand-100 to-accent-100 text-brand-300">
        <Store className="size-20" />
      </div>
    );
  }
  const n = photos.length;
  const go = (d) => setI((x) => (x + d + n) % n);
  return (
    <div>
      <div className="relative overflow-hidden rounded-2xl bg-slate-900">
        <img src={photos[i].url} alt={`${name} photo ${i + 1}`} className="aspect-[16/9] w-full object-contain" />
        {n > 1 && (
          <>
            <button
              onClick={() => go(-1)}
              className="absolute left-3 top-1/2 -translate-y-1/2 rounded-full bg-white/85 p-2 shadow hover:bg-white"
              aria-label="Previous photo"
            >
              <ChevronLeft className="size-5" />
            </button>
            <button
              onClick={() => go(1)}
              className="absolute right-3 top-1/2 -translate-y-1/2 rounded-full bg-white/85 p-2 shadow hover:bg-white"
              aria-label="Next photo"
            >
              <ChevronRight className="size-5" />
            </button>
            <span className="absolute bottom-3 right-3 rounded-full bg-black/60 px-2.5 py-1 text-xs font-semibold text-white">
              {i + 1} / {n}
            </span>
          </>
        )}
      </div>
      {n > 1 && (
        <div className="mt-3 flex gap-2 overflow-x-auto pb-1">
          {photos.map((p, k) => (
            <button
              key={p.id}
              onClick={() => setI(k)}
              className={cn(
                "size-16 shrink-0 overflow-hidden rounded-lg ring-2 transition-all sm:size-20",
                k === i ? "ring-brand-500" : "ring-transparent opacity-70 hover:opacity-100",
              )}
            >
              <img src={p.url} alt="" className="size-full object-cover" />
            </button>
          ))}
        </div>
      )}
    </div>
  );
}
