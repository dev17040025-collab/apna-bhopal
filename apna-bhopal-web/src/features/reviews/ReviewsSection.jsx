import { useEffect, useState } from "react";
import { Link, useLocation } from "react-router-dom";
import { MessageSquare, UserCircle2 } from "lucide-react";
import { useMyReview, useReviewSummary, useSaveReview } from "./reviewsApi";
import { StarPicker, Stars } from "./StarRating";
import { useAuth } from "@/features/auth/authStore";
import { Button } from "@/components/ui/Button";
import { TextArea } from "@/components/ui/Field";
import { Card } from "@/components/ui/Card";
import { ListSkeleton } from "@/components/ui/Skeleton";
import { toast } from "@/components/ui/toast";
import { errorMessage } from "@/lib/api";
import { formatDate } from "@/lib/format";

function WriteReview({ slug }) {
  const { isLoggedIn } = useAuth();
  const location = useLocation();
  const mine = useMyReview(slug, isLoggedIn);
  const save = useSaveReview(slug);
  const [rating, setRating] = useState(0);
  const [comment, setComment] = useState("");
  const [err, setErr] = useState("");
  useEffect(() => {
    const r = mine.data?.review;
    if (r) {
      setRating(r.rating);
      setComment(r.comment ?? "");
    }
  }, [mine.data]);
  if (!isLoggedIn) {
    return (
      <Card className="flex flex-col items-start gap-3 p-5 sm:flex-row sm:items-center sm:justify-between">
        <div>
          <p className="font-semibold text-slate-900">Aapka experience kaisa raha?</p>
          <p className="text-sm text-slate-500">Review likhne ke liye login karein.</p>
        </div>
        <Link to={`/login?next=${encodeURIComponent(location.pathname)}`}>
          <Button>Login karke review likhein</Button>
        </Link>
      </Card>
    );
  }
  const already = mine.data?.reviewed;
  const submit = () => {
    if (rating < 1) return setErr("Star rating chunein");
    setErr("");
    save.mutate(
      { rating, comment: comment.trim() || null },
      {
        onSuccess: () => toast.success(already ? "Review update ho gaya" : "Review ke liye shukriya!"),
        onError: (e) => setErr(errorMessage(e)),
      },
    );
  };
  return (
    <Card className="p-5">
      <p className="mb-3 font-semibold text-slate-900">{already ? "Apna review badlein" : "Review likhein"}</p>
      <StarPicker value={rating} onChange={setRating} />
      <TextArea
        className="mt-3"
        maxLength={500}
        placeholder="Apna experience batayein (optional)"
        value={comment}
        onChange={(e) => setComment(e.target.value)}
      />
      <div className="mt-1 flex justify-between text-xs text-slate-400">
        <span className="font-medium text-red-600">{err}</span>
        <span>{comment.length}/500</span>
      </div>
      <Button className="mt-3" loading={save.isPending} onClick={submit}>
        {already ? "Update karein" : "Review submit karein"}
      </Button>
    </Card>
  );
}

export function ReviewsSection({ slug }) {
  const summary = useReviewSummary(slug);
  const data = summary.data;
  const dist = [5, 4, 3, 2, 1].map((s) => ({ s, n: data?.reviews.filter((r) => r.rating === s).length ?? 0 }));
  return (
    <section className="mt-10">
      <h2 className="mb-4 flex items-center gap-2 text-xl font-extrabold">
        <MessageSquare className="size-5 text-brand-600" /> Reviews
      </h2>

      {summary.isLoading ? (
        <ListSkeleton rows={3} />
      ) : summary.isError ? (
        <Card className="p-5 text-sm text-slate-500">
          Reviews abhi load nahi ho paye (review-service :8082 chal raha hai?).
        </Card>
      ) : (
        <div className="grid gap-6 lg:grid-cols-[280px_1fr]">
          <Card className="h-fit p-5">
            <p className="text-4xl font-extrabold">{data && data.count > 0 ? data.average.toFixed(1) : "–"}</p>
            <Stars value={data?.average ?? 0} size="md" />
            <p className="mt-1 text-sm text-slate-500">{data?.count ?? 0} reviews</p>
            <div className="mt-4 space-y-1.5">
              {dist.map(({ s, n }) => (
                <div key={s} className="flex items-center gap-2 text-xs">
                  <span className="w-3 font-semibold text-slate-600">{s}</span>
                  <div className="h-2 flex-1 overflow-hidden rounded-full bg-slate-100">
                    <div
                      className="h-full rounded-full bg-amber-400"
                      style={{ width: `${data?.count ? (n / data.count) * 100 : 0}%` }}
                    />
                  </div>
                  <span className="w-5 text-right text-slate-400">{n}</span>
                </div>
              ))}
            </div>
          </Card>

          <div className="space-y-4">
            <WriteReview slug={slug} />
            {data && data.reviews.length > 0 ? (
              data.reviews.map((r) => (
                <Card key={r.id} className="p-5">
                  <div className="flex items-center justify-between gap-2">
                    <div className="flex items-center gap-2">
                      <UserCircle2 className="size-8 text-slate-300" />
                      <div>
                        <p className="text-sm font-semibold">{r.userName || "Customer"}</p>
                        <p className="text-xs text-slate-400">{formatDate(r.createdAt)}</p>
                      </div>
                    </div>
                    <Stars value={r.rating} />
                  </div>
                  {r.comment && <p className="mt-3 whitespace-pre-line text-sm text-slate-700">{r.comment}</p>}
                </Card>
              ))
            ) : (
              <p className="text-sm text-slate-500">Abhi koi review nahi. Pehla review aap likhiye!</p>
            )}
          </div>
        </div>
      )}
    </section>
  );
}
