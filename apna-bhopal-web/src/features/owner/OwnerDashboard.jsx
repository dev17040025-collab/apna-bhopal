import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { AlertCircle, ExternalLink, ImagePlus, Pencil, Plus, Store, Trash2 } from "lucide-react";
import { useDeleteBusiness, useMyBusinesses } from "./ownerApi";
import { Button } from "@/components/ui/Button";
import { Card, PageHeader } from "@/components/ui/Card";
import { StatusBadge, FeaturedBadge, VerifiedBadge } from "@/components/ui/Badge";
import { ListSkeleton } from "@/components/ui/Skeleton";
import { EmptyState, ErrorState } from "@/components/ui/States";
import { ConfirmDialog } from "@/components/ui/Modal";
import { toast } from "@/components/ui/toast";
import { errorMessage } from "@/lib/api";
import { categoryLabel, coverPhoto, formatDate } from "@/lib/format";

function Stat({ label, value, tone }) {
  return (
    <Card className="p-4">
      <p className="text-xs font-semibold uppercase tracking-wide text-slate-500">{label}</p>
      <p className={`mt-1 text-2xl font-extrabold ${tone}`}>{value}</p>
    </Card>
  );
}

export function OwnerDashboard() {
  const navigate = useNavigate();
  const { data, isLoading, isError, error, refetch } = useMyBusinesses();
  const del = useDeleteBusiness();
  const [toDelete, setToDelete] = useState(null);
  const count = (s) => data?.filter((b) => b.status === s).length ?? 0;
  const confirmDelete = () => {
    if (!toDelete) return;
    del.mutate(toDelete.id, {
      onSuccess: () => {
        toast.success("Business delete ho gayi");
        setToDelete(null);
      },
      onError: (e) => toast.error(errorMessage(e)),
    });
  };
  return (
    <div className="container-page py-8">
      <PageHeader
        title="Meri Businesses"
        subtitle="Apni listings dekhein, badlein aur photos jodein"
        action={
          <Button variant="accent" icon={<Plus className="size-4" />} onClick={() => navigate("/owner/new")}>
            Nayi business jodein
          </Button>
        }
      />

      {data && data.length > 0 && (
        <div className="mb-6 grid grid-cols-2 gap-3 sm:grid-cols-4">
          <Stat label="Total" value={data.length} tone="text-slate-900" />
          <Stat label="Live" value={count("LIVE")} tone="text-emerald-600" />
          <Stat label="Pending" value={count("PENDING")} tone="text-amber-600" />
          <Stat label="Rejected" value={count("REJECTED")} tone="text-red-600" />
        </div>
      )}

      {isLoading ? (
        <ListSkeleton rows={3} />
      ) : isError ? (
        <ErrorState error={error} onRetry={() => refetch()} />
      ) : !data || data.length === 0 ? (
        <EmptyState
          icon={<Store className="size-6" />}
          title="Abhi koi business nahi"
          text="Apni pehli business jodein. Admin approval ke baad wo sabko dikhegi."
          action={
            <Button variant="accent" icon={<Plus className="size-4" />} onClick={() => navigate("/owner/new")}>
              Business jodein
            </Button>
          }
        />
      ) : (
        <div className="space-y-4">
          {data.map((b) => {
            const img = coverPhoto(b);
            return (
              <Card key={b.id} className="flex flex-col gap-4 p-4 sm:flex-row">
                <div className="aspect-[4/3] w-full shrink-0 overflow-hidden rounded-xl bg-gradient-to-br from-brand-100 to-accent-100 sm:w-44">
                  {img ? (
                    <img src={img} alt="" className="size-full object-cover" />
                  ) : (
                    <Store className="m-auto mt-8 size-10 text-brand-300" />
                  )}
                </div>
                <div className="min-w-0 flex-1">
                  <div className="flex flex-wrap items-center gap-2">
                    <h2 className="text-lg font-bold">{b.name}</h2>
                    <StatusBadge status={b.status} />
                    {b.verified && <VerifiedBadge />}
                    {b.featured && <FeaturedBadge />}
                  </div>
                  <p className="mt-0.5 text-sm text-slate-500">
                    {categoryLabel(b)} · {b.area} · {b.photos.length} photos · Added {formatDate(b.createdAt)}
                  </p>
                  {b.status === "REJECTED" && b.rejectReason && (
                    <p className="mt-2 flex items-start gap-2 rounded-lg bg-red-50 p-2.5 text-sm text-red-700">
                      <AlertCircle className="mt-0.5 size-4 shrink-0" />
                      <span>
                        <b>Reject ka karan:</b> {b.rejectReason}. Sudhar kar dobara save karein, phir se review hoga.
                      </span>
                    </p>
                  )}
                  {b.status === "PENDING" && (
                    <p className="mt-2 text-sm text-amber-700">
                      Admin review kar rahe hain. Approve hote hi business live ho jayegi.
                    </p>
                  )}
                  <div className="mt-3 flex flex-wrap gap-2">
                    <Button
                      size="sm"
                      variant="outline"
                      icon={<Pencil className="size-3.5" />}
                      onClick={() => navigate(`/owner/edit/${b.id}`)}
                    >
                      Edit
                    </Button>
                    <Button
                      size="sm"
                      variant="outline"
                      icon={<ImagePlus className="size-3.5" />}
                      onClick={() => navigate(`/owner/edit/${b.id}?step=3`)}
                    >
                      Photos
                    </Button>
                    {b.status === "LIVE" && (
                      <Link to={`/b/${b.slug}`}>
                        <Button size="sm" variant="ghost" icon={<ExternalLink className="size-3.5" />}>
                          Public page
                        </Button>
                      </Link>
                    )}
                    <Button
                      size="sm"
                      variant="ghost"
                      className="text-red-600 hover:bg-red-50"
                      icon={<Trash2 className="size-3.5" />}
                      onClick={() => setToDelete(b)}
                    >
                      Delete
                    </Button>
                  </div>
                </div>
              </Card>
            );
          })}
        </div>
      )}

      <ConfirmDialog
        open={!!toDelete}
        title="Business delete karein?"
        text={`"${toDelete?.name}" hamesha ke liye hat jayegi: photos aur reviews bhi. Ye wapas nahi hoga.`}
        confirmLabel="Haan, delete karein"
        danger
        loading={del.isPending}
        onConfirm={confirmDelete}
        onClose={() => setToDelete(null)}
      />
    </div>
  );
}
