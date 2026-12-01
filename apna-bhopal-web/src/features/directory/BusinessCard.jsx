import { Link } from "react-router-dom";
import { MapPin, Store } from "lucide-react";
import { categoryLabel, coverPhoto } from "@/lib/format";
import { FeaturedBadge, VerifiedBadge } from "@/components/ui/Badge";
import { RatingPill } from "./RatingPill";

export function BusinessCard({ b }) {
  const img = coverPhoto(b);
  return (
    <Link
      to={`/b/${b.slug}`}
      className="group flex flex-col overflow-hidden rounded-2xl border border-slate-200 bg-white shadow-sm transition-all hover:-translate-y-0.5 hover:shadow-lg"
    >
      <div className="relative aspect-[4/3] overflow-hidden bg-gradient-to-br from-brand-100 to-accent-100">
        {img ? (
          <img
            src={img}
            alt={b.name}
            loading="lazy"
            className="size-full object-cover transition-transform duration-300 group-hover:scale-105"
          />
        ) : (
          <div className="flex size-full items-center justify-center text-brand-300">
            <Store className="size-14" />
          </div>
        )}
        <div className="absolute left-3 top-3 flex gap-1.5">{b.featured && <FeaturedBadge />}</div>
      </div>
      <div className="flex flex-1 flex-col p-4">
        <div className="flex items-start justify-between gap-2">
          <h3 className="line-clamp-1 font-bold text-slate-900 group-hover:text-brand-700">{b.name}</h3>
          <RatingPill slug={b.slug} />
        </div>
        <div className="mt-1 flex items-center gap-2">
          <span className="text-xs font-semibold text-accent-600">{categoryLabel(b)}</span>
          {b.verified && <VerifiedBadge />}
        </div>
        <p className="mt-2 line-clamp-2 text-sm text-slate-500">{b.description}</p>
        <p className="mt-auto flex items-center gap-1 pt-3 text-xs font-medium text-slate-500">
          <MapPin className="size-3.5" /> {b.area}, {b.city}
        </p>
      </div>
    </Link>
  );
}
