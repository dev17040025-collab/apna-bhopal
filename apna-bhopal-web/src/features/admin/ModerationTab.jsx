import { useState } from "react";
import { Link } from "react-router-dom";
import { BadgeCheck, Check, ExternalLink, Phone, Star, Store, Trash2, User, X } from "lucide-react";
import { adminApi, PUBLIC_KEYS, useAdminBusinesses, useAdminMutation } from "./adminApi";
import { Button } from "@/components/ui/Button";
import { Card, PageHeader } from "@/components/ui/Card";
import { FeaturedBadge, StatusBadge, VerifiedBadge } from "@/components/ui/Badge";
import { ListSkeleton } from "@/components/ui/Skeleton";
import { EmptyState, ErrorState } from "@/components/ui/States";
import { ConfirmDialog, Modal } from "@/components/ui/Modal";
import { Field, TextArea } from "@/components/ui/Field";
import { toast } from "@/components/ui/toast";
import { errorMessage } from "@/lib/api";
import { categoryLabel, coverPhoto, formatDate } from "@/lib/format";
import { cn } from "@/lib/cn";

const FILTERS = [
  { key: "PENDING", label: "Pending" },
  { key: "LIVE", label: "Live" },
  { key: "REJECTED", label: "Rejected" },
  { key: "ALL", label: "Sab" },
];

const KEYS = [["admin", "businesses"], ...PUBLIC_KEYS];

export function ModerationTab() {
  const [filter, setFilter] = useState("PENDING");
  const list = useAdminBusinesses(filter);
  const [rejecting, setRejecting] = useState(null);
  const [reason, setReason] = useState("");
  const [reasonErr, setReasonErr] = useState("");
  const [deleting, setDeleting] = useState(null);
  const [busyId, setBusyId] = useState(null);
  const approve = useAdminMutation((id) => adminApi.approve(id), KEYS);
  const reject = useAdminMutation(({ id, reason }) => adminApi.reject(id, reason), KEYS);
  const featured = useAdminMutation(({ id, on }) => adminApi.featured(id, { featured: on }), KEYS);
  const verified = useAdminMutation(({ id, on }) => adminApi.verified(id, on), KEYS);
  const remove = useAdminMutation((id) => adminApi.deleteBusiness(id), KEYS);
  const run = (id, action, ok) => {
    setBusyId(id);
    action()
      .then(() => toast.success(ok))
      .catch((e) => toast.error(errorMessage(e)))
      .finally(() => setBusyId(null));
  };
  const submitReject = () => {
    if (!rejecting) return;
    const r = reason.trim();
    if (r.length < 5) return setReasonErr("Kam se kam 5 akshar ka karan likhein");
    if (r.length > 255) return setReasonErr("Karan 255 akshar se chhota rakhein");
    reject.mutate(
      { id: rejecting.business.id, reason: r },
      {
        onSuccess: () => {
          toast.success("Business reject kar di");
          setRejecting(null);
        },
        onError: (e) => setReasonErr(errorMessage(e)),
      },
    );
  };
  return (
    <div>
      <PageHeader
        title="Business Moderation"
        subtitle="Nayi listings approve/reject karein, verified aur featured set karein"
      />

      <div className="mb-5 flex gap-1 overflow-x-auto rounded-xl bg-white p-1 shadow-sm ring-1 ring-slate-200 sm:w-fit">
        {FILTERS.map((f) => (
          <button
            key={f.key}
            onClick={() => setFilter(f.key)}
            className={cn(
              "shrink-0 rounded-lg px-4 py-2 text-sm font-semibold transition-colors",
              filter === f.key ? "bg-brand-600 text-white" : "text-slate-600 hover:bg-slate-100",
            )}
          >
            {f.label}
          </button>
        ))}
      </div>

      {list.isLoading ? (
        <ListSkeleton />
      ) : list.isError ? (
        <ErrorState error={list.error} onRetry={() => list.refetch()} />
      ) : !list.data?.length ? (
        <EmptyState title={filter === "PENDING" ? "Sab clear! Koi pending business nahi" : "Yahan koi business nahi"} />
      ) : (
        <div className="space-y-4">
          {list.data.map((row) => {
            const b = row.business;
            const img = coverPhoto(b);
            const busy = busyId === b.id;
            return (
              <Card key={b.id} className={cn("flex flex-col gap-4 p-4 md:flex-row", busy && "opacity-60")}>
                <div className="aspect-[4/3] w-full shrink-0 overflow-hidden rounded-xl bg-gradient-to-br from-brand-100 to-accent-100 md:w-48">
                  {img ? (
                    <img src={img} alt="" className="size-full object-cover" />
                  ) : (
                    <Store className="m-auto mt-10 size-10 text-brand-300" />
                  )}
                </div>
                <div className="min-w-0 flex-1">
                  <div className="flex flex-wrap items-center gap-2">
                    <h3 className="text-lg font-bold">{b.name}</h3>
                    <StatusBadge status={b.status} />
                    {b.verified && <VerifiedBadge />}
                    {b.featured && <FeaturedBadge />}
                  </div>
                  <p className="text-sm text-slate-500">
                    {categoryLabel(b)}
                    {!b.category && b.customCategory ? " (custom)" : ""} · {b.area} · {formatDate(b.createdAt)} ·{" "}
                    {b.photos.length} photos
                  </p>
                  <p className="mt-2 line-clamp-3 text-sm text-slate-700">{b.description}</p>
                  <div className="mt-2 flex flex-wrap gap-x-4 gap-y-1 text-xs text-slate-500">
                    <span className="flex items-center gap-1">
                      <Phone className="size-3.5" /> {b.phone}
                    </span>
                    <span className="flex items-center gap-1">
                      <User className="size-3.5" /> Owner: {row.ownerName || "—"} ({row.ownerMobile || "—"})
                    </span>
                  </div>
                  {b.status === "REJECTED" && b.rejectReason && (
                    <p className="mt-2 text-xs text-red-600">Karan: {b.rejectReason}</p>
                  )}

                  <div className="mt-3 flex flex-wrap gap-2">
                    {b.status !== "LIVE" && (
                      <Button
                        size="sm"
                        variant="success"
                        disabled={busy}
                        icon={<Check className="size-3.5" />}
                        onClick={() =>
                          run(b.id, () => approve.mutateAsync(b.id), "Business approve ho gayi, ab live hai")
                        }
                      >
                        Approve
                      </Button>
                    )}
                    {b.status !== "REJECTED" && (
                      <Button
                        size="sm"
                        variant="outline"
                        className="text-red-600"
                        disabled={busy}
                        icon={<X className="size-3.5" />}
                        onClick={() => {
                          setRejecting(row);
                          setReason("");
                          setReasonErr("");
                        }}
                      >
                        Reject
                      </Button>
                    )}
                    <Button
                      size="sm"
                      variant="outline"
                      disabled={busy}
                      icon={<BadgeCheck className="size-3.5" />}
                      onClick={() =>
                        run(
                          b.id,
                          () => verified.mutateAsync({ id: b.id, on: !b.verified }),
                          b.verified ? "Verified hata diya" : "Verified badge laga diya",
                        )
                      }
                    >
                      {b.verified ? "Unverify" : "Verify"}
                    </Button>
                    {b.status === "LIVE" && (
                      <Button
                        size="sm"
                        variant="outline"
                        disabled={busy}
                        icon={<Star className={cn("size-3.5", b.featured && "fill-current")} />}
                        onClick={() =>
                          run(
                            b.id,
                            () => featured.mutateAsync({ id: b.id, on: !b.featured }),
                            b.featured ? "Featured hata diya" : "30 din ke liye featured",
                          )
                        }
                      >
                        {b.featured ? "Unfeature" : "Feature (30 din)"}
                      </Button>
                    )}
                    {b.status === "LIVE" && (
                      <Link to={`/b/${b.slug}`} target="_blank">
                        <Button size="sm" variant="ghost" icon={<ExternalLink className="size-3.5" />}>
                          Dekhein
                        </Button>
                      </Link>
                    )}
                    <Button
                      size="sm"
                      variant="ghost"
                      className="text-red-600 hover:bg-red-50"
                      disabled={busy}
                      icon={<Trash2 className="size-3.5" />}
                      onClick={() => setDeleting(row)}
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

      <Modal
        open={!!rejecting}
        onClose={() => setRejecting(null)}
        title={`Reject: ${rejecting?.business.name ?? ""}`}
        footer={
          <>
            <Button variant="outline" onClick={() => setRejecting(null)}>
              Cancel
            </Button>
            <Button variant="danger" loading={reject.isPending} onClick={submitReject}>
              Reject karein
            </Button>
          </>
        }
      >
        <Field
          label="Reject ka karan"
          required
          error={reasonErr}
          hint="Owner ko ye karan dikhega, taaki wo sudhar sake."
        >
          <TextArea
            autoFocus
            maxLength={255}
            value={reason}
            error={reasonErr}
            onChange={(e) => setReason(e.target.value)}
            placeholder="Jaise: Phone number galat hai, photo saaf nahi hai"
          />
        </Field>
      </Modal>

      <ConfirmDialog
        open={!!deleting}
        title="Business delete karein?"
        text={`"${deleting?.business.name}" hamesha ke liye hat jayegi, photos aur reviews ke saath.`}
        confirmLabel="Delete"
        danger
        loading={remove.isPending}
        onConfirm={() =>
          deleting &&
          remove.mutate(deleting.business.id, {
            onSuccess: () => {
              toast.success("Business delete ho gayi");
              setDeleting(null);
            },
            onError: (e) => toast.error(errorMessage(e)),
          })
        }
        onClose={() => setDeleting(null)}
      />
    </div>
  );
}
