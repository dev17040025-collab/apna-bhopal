import { Link } from "react-router-dom";
import { MessageSquareText } from "lucide-react";
import { useMyReviews } from "./reviewsApi";
import { Stars } from "./StarRating";
import { Card, PageHeader } from "@/components/ui/Card";
import { ListSkeleton } from "@/components/ui/Skeleton";
import { EmptyState, ErrorState } from "@/components/ui/States";
import { Button } from "@/components/ui/Button";
import { formatDate } from "@/lib/format";

export function MyReviewsPage() {
  const { data, isLoading, isError, error, refetch } = useMyReviews();
  return (
    <div className="container-page max-w-3xl py-8">
      <PageHeader title="Mere Reviews" subtitle="Aapne jo reviews likhe hain" />
      {isLoading ? (
        <ListSkeleton />
      ) : isError ? (
        <ErrorState error={error} onRetry={() => refetch()} />
      ) : data && data.length > 0 ? (
        <div className="space-y-3">
          {data.map((r) => (
            <Card key={r.id} className="p-5">
              <div className="flex items-start justify-between gap-3">
                <div>
                  <Link to={`/b/${r.businessSlug}`} className="font-bold text-slate-900 hover:text-brand-700">
                    {r.businessName}
                  </Link>
                  <p className="text-xs text-slate-400">{formatDate(r.createdAt)}</p>
                </div>
                <Stars value={r.rating} />
              </div>
              {r.comment && <p className="mt-2 text-sm text-slate-700">{r.comment}</p>}
              <Link
                to={`/b/${r.businessSlug}`}
                className="mt-3 inline-block text-sm font-semibold text-brand-700 hover:underline"
              >
                Review badlein →
              </Link>
            </Card>
          ))}
        </div>
      ) : (
        <EmptyState
          icon={<MessageSquareText className="size-6" />}
          title="Abhi koi review nahi likha"
          text="Kisi business ko visit kiya? Uska review likhiye."
          action={
            <Link to="/businesses">
              <Button>Businesses dekhein</Button>
            </Link>
          }
        />
      )}
    </div>
  );
}
