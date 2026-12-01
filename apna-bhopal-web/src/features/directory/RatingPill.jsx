import { Star } from "lucide-react";
import { useReviewSummary } from "@/features/reviews/reviewsApi";

/** Average rating from review-service. Hidden while loading, or if the service is down / no reviews. */
export function RatingPill({ slug }) {
  const { data } = useReviewSummary(slug);
  if (!data || data.count === 0) {
    return <span className="text-xs font-medium text-slate-400">Naya</span>;
  }
  return (
    <span className="inline-flex items-center gap-1 rounded-md bg-emerald-600 px-1.5 py-0.5 text-xs font-bold text-white">
      {data.average.toFixed(1)} <Star className="size-3 fill-current" />
      <span className="font-medium text-emerald-100">({data.count})</span>
    </span>
  );
}
