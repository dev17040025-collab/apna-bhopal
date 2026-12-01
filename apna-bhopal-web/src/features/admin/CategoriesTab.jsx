import { useState } from "react";
import { Pencil, Plus } from "lucide-react";
import { adminApi, PUBLIC_KEYS, useAdminCategories, useAdminMutation } from "./adminApi";
import { Button } from "@/components/ui/Button";
import { Card, PageHeader } from "@/components/ui/Card";
import { Badge } from "@/components/ui/Badge";
import { ListSkeleton } from "@/components/ui/Skeleton";
import { EmptyState, ErrorState } from "@/components/ui/States";
import { Modal } from "@/components/ui/Modal";
import { Field, TextInput } from "@/components/ui/Field";
import { toast } from "@/components/ui/toast";
import { errorMessage } from "@/lib/api";

const KEYS = [["admin", "categories"], ...PUBLIC_KEYS];

export function CategoriesTab() {
  const list = useAdminCategories();
  const [editing, setEditing] = useState(null);
  const [form, setForm] = useState({ name: "", icon: "", active: true });
  const [err, setErr] = useState("");
  const create = useAdminMutation((b) => adminApi.createCategory(b), KEYS);
  const update = useAdminMutation(({ id, b }) => adminApi.updateCategory(id, b), KEYS);
  const open = (c) => {
    setEditing(c);
    setErr("");
    setForm(
      c === "new" ? { name: "", icon: "", active: true } : { name: c.name, icon: c.icon ?? "", active: c.active },
    );
  };
  const save = () => {
    const body = { name: form.name.trim(), icon: form.icon?.trim() || null, active: form.active };
    if (body.name.length < 2) return setErr("Category ka naam likhein");
    const opts = {
      onSuccess: () => {
        toast.success("Category save ho gayi");
        setEditing(null);
      },
      onError: (e) => setErr(errorMessage(e)),
    };
    if (editing === "new") create.mutate(body, opts);
    else if (editing) update.mutate({ id: editing.id, b: body }, opts);
  };
  const toggle = (c) =>
    update.mutate(
      { id: c.id, b: { name: c.name, icon: c.icon, active: !c.active } },
      {
        onSuccess: () => toast.success(c.active ? "Category band kar di" : "Category chalu kar di"),
        onError: (e) => toast.error(errorMessage(e)),
      },
    );
  return (
    <div>
      <PageHeader
        title="Categories"
        subtitle="Band ki gayi category website par nahi dikhti"
        action={
          <Button icon={<Plus className="size-4" />} onClick={() => open("new")}>
            Nayi category
          </Button>
        }
      />
      {list.isLoading ? (
        <ListSkeleton />
      ) : list.isError ? (
        <ErrorState error={list.error} onRetry={() => list.refetch()} />
      ) : !list.data?.length ? (
        <EmptyState title="Koi category nahi" />
      ) : (
        <Card className="divide-y divide-slate-100">
          {list.data.map((c) => (
            <div key={c.id} className="flex items-center gap-3 px-4 py-3">
              <span className="flex size-10 items-center justify-center rounded-full bg-brand-50 text-xl">
                {c.icon || "🏪"}
              </span>
              <div className="min-w-0 flex-1">
                <p className="font-semibold">{c.name}</p>
                <p className="text-xs text-slate-400">/{c.slug}</p>
              </div>
              <Badge tone={c.active ? "green" : "slate"}>{c.active ? "Active" : "Band"}</Badge>
              <Button size="sm" variant="outline" onClick={() => toggle(c)}>
                {c.active ? "Band karein" : "Chalu karein"}
              </Button>
              <Button
                size="sm"
                variant="ghost"
                icon={<Pencil className="size-3.5" />}
                onClick={() => open(c)}
                aria-label="Edit"
              />
            </div>
          ))}
        </Card>
      )}

      <Modal
        open={editing !== null}
        onClose={() => setEditing(null)}
        title={editing === "new" ? "Nayi category" : "Category edit"}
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
          <Field label="Naam" required error={err}>
            <TextInput
              autoFocus
              maxLength={60}
              value={form.name}
              onChange={(e) => setForm({ ...form, name: e.target.value })}
              placeholder="Jaise: Pet Shop"
            />
          </Field>
          <Field label="Icon (emoji)">
            <TextInput
              maxLength={8}
              value={form.icon ?? ""}
              onChange={(e) => setForm({ ...form, icon: e.target.value })}
              placeholder="🐶"
            />
          </Field>
          <label className="flex items-center gap-2 text-sm font-medium">
            <input
              type="checkbox"
              className="size-4 accent-brand-600"
              checked={form.active}
              onChange={(e) => setForm({ ...form, active: e.target.checked })}
            />
            Active (website par dikhegi)
          </label>
        </div>
      </Modal>
    </div>
  );
}
