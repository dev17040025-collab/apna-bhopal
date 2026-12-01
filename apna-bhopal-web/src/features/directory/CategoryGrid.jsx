import { Link } from "react-router-dom";
import { Skeleton } from "@/components/ui/Skeleton";

export function CategoryGrid({ items, loading, limit }) {
  if (loading) {
    return (
      <div className="grid grid-cols-3 gap-3 sm:grid-cols-4 lg:grid-cols-6">
        {Array.from({ length: 12 }, (_, i) => (
          <Skeleton key={i} className="h-24" />
        ))}
      </div>
    );
  }
  const list = limit ? (items ?? []).slice(0, limit) : (items ?? []);
  return (
    <div className="grid grid-cols-3 gap-3 sm:grid-cols-4 lg:grid-cols-6">
      {list.map((c) => (
        <Link
          key={c.id}
          to={`/businesses?category=${encodeURIComponent(c.slug)}`}
          className="group flex flex-col items-center justify-center gap-2 rounded-2xl border border-slate-200 bg-white px-2 py-4 text-center shadow-sm transition-all hover:-translate-y-0.5 hover:border-brand-200 hover:shadow-md"
        >
          <span className="flex size-12 items-center justify-center rounded-full bg-brand-50 text-2xl transition-colors group-hover:bg-accent-50">
            {c.icon || "🏪"}
          </span>
          <span className="line-clamp-2 text-xs font-semibold text-slate-700 sm:text-sm">{c.name}</span>
        </Link>
      ))}
    </div>
  );
}
