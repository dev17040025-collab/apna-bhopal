import { useEffect, useState } from "react";
import { ChevronLeft, ChevronRight } from "lucide-react";
import { cn } from "@/lib/cn";

/** Auto-sliding banners (pauses on hover). External links open in a new tab. */
export function BannerCarousel({ banners }) {
  const [i, setI] = useState(0);
  const [paused, setPaused] = useState(false);
  const n = banners.length;
  useEffect(() => {
    if (n < 2 || paused) return;
    const t = window.setInterval(() => setI((x) => (x + 1) % n), 5000);
    return () => window.clearInterval(t);
  }, [n, paused]);
  if (n === 0) return null;
  const go = (d) => setI((x) => (x + d + n) % n);
  return (
    <div
      className="relative overflow-hidden rounded-2xl bg-slate-200 shadow-sm"
      onMouseEnter={() => setPaused(true)}
      onMouseLeave={() => setPaused(false)}
    >
      <div
        className="flex transition-transform duration-500 ease-out"
        style={{ transform: `translateX(-${i * 100}%)` }}
      >
        {banners.map((b) => {
          const img = (
            <img src={b.imageUrl} alt={b.title} className="aspect-[3/1] w-full shrink-0 object-cover sm:aspect-[4/1]" />
          );
          const external = b.linkUrl?.startsWith("http");
          return (
            <div key={b.id} className="relative w-full shrink-0">
              {b.linkUrl ? (
                <a
                  href={b.linkUrl}
                  target={external ? "_blank" : undefined}
                  rel={external ? "noopener noreferrer" : undefined}
                >
                  {img}
                </a>
              ) : (
                img
              )}
              <div className="pointer-events-none absolute inset-x-0 bottom-0 bg-gradient-to-t from-black/60 to-transparent p-4">
                <p className="text-sm font-bold text-white sm:text-lg">{b.title}</p>
              </div>
            </div>
          );
        })}
      </div>
      {n > 1 && (
        <>
          <button
            onClick={() => go(-1)}
            className="absolute left-2 top-1/2 -translate-y-1/2 rounded-full bg-white/80 p-1.5 shadow hover:bg-white"
            aria-label="Previous banner"
          >
            <ChevronLeft className="size-5" />
          </button>
          <button
            onClick={() => go(1)}
            className="absolute right-2 top-1/2 -translate-y-1/2 rounded-full bg-white/80 p-1.5 shadow hover:bg-white"
            aria-label="Next banner"
          >
            <ChevronRight className="size-5" />
          </button>
          <div className="absolute bottom-2 right-3 flex gap-1.5">
            {banners.map((b, k) => (
              <button
                key={b.id}
                onClick={() => setI(k)}
                aria-label={`Banner ${k + 1}`}
                className={cn("h-1.5 rounded-full transition-all", k === i ? "w-5 bg-white" : "w-1.5 bg-white/60")}
              />
            ))}
          </div>
        </>
      )}
    </div>
  );
}
