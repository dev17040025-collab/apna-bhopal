import { useState } from "react";
import { Pencil, Plus, Trash2 } from "lucide-react";
import { adminApi, PUBLIC_KEYS, useAdminBanners, useAdminMutation } from "./adminApi";
import { Button } from "@/components/ui/Button";
import { Card, PageHeader } from "@/components/ui/Card";
import { Badge } from "@/components/ui/Badge";
import { ListSkeleton } from "@/components/ui/Skeleton";
import { EmptyState, ErrorState } from "@/components/ui/States";
import { ConfirmDialog, Modal } from "@/components/ui/Modal";
import { Field, Select, TextInput } from "@/components/ui/Field";
import { toast } from "@/components/ui/toast";
import { errorMessage } from "@/lib/api";
import { formatDate } from "@/lib/format";

const KEYS = [["admin", "banners"], ...PUBLIC_KEYS];

const EMPTY = { title: "", imageUrl: "", linkUrl: "", placement: "HOME", startDate: "", endDate: "", active: true };

function toRequest(f) {
  return {
    title: f.title.trim(),
    imageUrl: f.imageUrl.trim(),
    linkUrl: f.linkUrl?.trim() || null,
    placement: f.placement,
    startDate: f.startDate || null,
    endDate: f.endDate || null,
    active: f.active,
  };
}

export function BannersTab() {
  const list = useAdminBanners();
  const [editing, setEditing] = useState(null);
  const [form, setForm] = useState(EMPTY);
  const [err, setErr] = useState("");
  const [deleting, setDeleting] = useState(null);
  const create = useAdminMutation((b) => adminApi.createBanner(b), KEYS);
  const update = useAdminMutation(({ id, b }) => adminApi.updateBanner(id, b), KEYS);
  const remove = useAdminMutation((id) => adminApi.deleteBanner(id), KEYS);
  const open = (b) => {
    setEditing(b);
    setErr("");
    setForm(
      b === "new"
        ? EMPTY
        : {
            title: b.title,
            imageUrl: b.imageUrl,
            linkUrl: b.linkUrl ?? "",
            placement: b.placement,
            startDate: b.startDate ?? "",
            endDate: b.endDate ?? "",
            active: b.active,
          },
    );
  };
  const save = () => {
    const body = toRequest(form);
    if (body.title.length < 2) return setErr("Title likhein");
    if (!/^(https?:\/\/|\/)/.test(body.imageUrl)) return setErr("Image URL / ya http se shuru hona chahiye");
    if (body.startDate && body.endDate && body.endDate < body.startDate)
      return setErr("End date start date ke baad honi chahiye");
    const opts = {
      onSuccess: () => {
        toast.success("Banner save ho gaya");
        setEditing(null);
      },
      onError: (e) => setErr(errorMessage(e)),
    };
    if (editing === "new") create.mutate(body, opts);
    else if (editing) update.mutate({ id: editing.id, b: body }, opts);
  };
  const toggle = (b) =>
    update.mutate(
      {
        id: b.id,
        b: {
          title: b.title,
          imageUrl: b.imageUrl,
          linkUrl: b.linkUrl,
          placement: b.placement,
          startDate: b.startDate,
          endDate: b.endDate,
          active: !b.active,
        },
      },
      {
        onSuccess: () => toast.success(b.active ? "Banner band" : "Banner chalu"),
        onError: (e) => toast.error(errorMessage(e)),
      },
    );
  return (
    <div>
      <PageHeader
        title="Banners"
        subtitle="Home page carousel ke banners"
        action={
          <Button icon={<Plus className="size-4" />} onClick={() => open("new")}>
            Naya banner
          </Button>
        }
      />
      {list.isLoading ? (
        <ListSkeleton />
      ) : list.isError ? (
        <ErrorState error={list.error} onRetry={() => list.refetch()} />
      ) : !list.data?.length ? (
        <EmptyState title="Koi banner nahi" text="Home page par offer ya announcement dikhane ke liye banner jodein." />
      ) : (
        <div className="grid gap-4 md:grid-cols-2">
          {list.data.map((b) => (
            <Card key={b.id} className="overflow-hidden">
              <img src={b.imageUrl} alt={b.title} className="aspect-[3/1] w-full bg-slate-100 object-cover" />
              <div className="p-4">
                <div className="flex flex-wrap items-center gap-2">
                  <h3 className="font-bold">{b.title}</h3>
                  <Badge tone={b.active ? "green" : "slate"}>{b.active ? "Active" : "Band"}</Badge>
                  <Badge tone="blue">{b.placement}</Badge>
                </div>
                <p className="mt-1 text-xs text-slate-500">
                  {b.startDate || b.endDate
                    ? `${formatDate(b.startDate) || "Abhi"} → ${formatDate(b.endDate) || "Hamesha"}`
                    : "Koi date limit nahi"}
                  {b.linkUrl ? ` · Link: ${b.linkUrl}` : ""}
                </p>
                <div className="mt-3 flex gap-2">
                  <Button size="sm" variant="outline" onClick={() => toggle(b)}>
                    {b.active ? "Band karein" : "Chalu karein"}
                  </Button>
                  <Button size="sm" variant="outline" icon={<Pencil className="size-3.5" />} onClick={() => open(b)}>
                    Edit
                  </Button>
                  <Button
                    size="sm"
                    variant="ghost"
                    className="text-red-600 hover:bg-red-50"
                    icon={<Trash2 className="size-3.5" />}
                    onClick={() => setDeleting(b)}
                  >
                    Delete
                  </Button>
                </div>
              </div>
            </Card>
          ))}
        </div>
      )}

      <Modal
        open={editing !== null}
        onClose={() => setEditing(null)}
        title={editing === "new" ? "Naya banner" : "Banner edit"}
        footer={
          <>
            <Button variant="outline" onClick={() => setEditing(null)}>
              Cancel
            </Button>
            <Button loading={create.isPending || update.isPending} onClick={save}>
              Save
            </Button>
          </>
        }
      >
        <div className="space-y-4">
          {err && <p className="rounded-lg bg-red-50 p-2.5 text-sm font-medium text-red-700">{err}</p>}
          <Field label="Title" required>
            <TextInput
              maxLength={120}
              value={form.title}
              onChange={(e) => setForm({ ...form, title: e.target.value })}
              placeholder="Diwali offer"
            />
          </Field>
          <Field label="Image URL" required hint="Jaise /uploads/banners/offer.jpg ya https://... (3:1 size best)">
            <TextInput
              maxLength={255}
              value={form.imageUrl}
              onChange={(e) => setForm({ ...form, imageUrl: e.target.value })}
            />
          </Field>
          {form.imageUrl && /^(https?:\/\/|\/)/.test(form.imageUrl) && (
            <img
              src={form.imageUrl}
              alt="Preview"
              className="aspect-[3/1] w-full rounded-lg bg-slate-100 object-cover"
            />
          )}
          <Field label="Link URL" hint="Banner click karne par kahan jaye (optional)">
            <TextInput
              maxLength={255}
              value={form.linkUrl ?? ""}
              onChange={(e) => setForm({ ...form, linkUrl: e.target.value })}
              placeholder="/businesses?category=food"
            />
          </Field>
          <div className="grid gap-4 sm:grid-cols-3">
            <Field label="Placement">
              <Select value={form.placement} onChange={(e) => setForm({ ...form, placement: e.target.value })}>
                <option value="HOME">HOME</option>
                <option value="CATEGORY">CATEGORY</option>
              </Select>
            </Field>
            <Field label="Start date">
              <TextInput
                type="date"
                value={form.startDate ?? ""}
                onChange={(e) => setForm({ ...form, startDate: e.target.value })}
              />
            </Field>
            <Field label="End date">
              <TextInput
                type="date"
                value={form.endDate ?? ""}
                onChange={(e) => setForm({ ...form, endDate: e.target.value })}
              />
            </Field>
          </div>
          <label className="flex items-center gap-2 text-sm font-medium">
            <input
              type="checkbox"
              className="size-4 accent-brand-600"
              checked={form.active}
              onChange={(e) => setForm({ ...form, active: e.target.checked })}
            />
            Active
          </label>
        </div>
      </Modal>

      <ConfirmDialog
        open={!!deleting}
        title="Banner delete karein?"
        text={`"${deleting?.title}" hat jayega.`}
        confirmLabel="Delete"
        danger
        loading={remove.isPending}
        onConfirm={() =>
          deleting &&
          remove.mutate(deleting.id, {
            onSuccess: () => {
              toast.success("Banner delete ho gaya");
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
