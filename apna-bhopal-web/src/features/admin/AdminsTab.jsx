import { useState } from "react";
import { ShieldCheck, UserMinus, UserPlus } from "lucide-react";
import { adminApi, useAdminMutation, useAdmins } from "./adminApi";
import { useAuth } from "@/features/auth/authStore";
import { Button } from "@/components/ui/Button";
import { Card, PageHeader } from "@/components/ui/Card";
import { Badge } from "@/components/ui/Badge";
import { ListSkeleton } from "@/components/ui/Skeleton";
import { EmptyState, ErrorState } from "@/components/ui/States";
import { ConfirmDialog } from "@/components/ui/Modal";
import { Field, TextInput } from "@/components/ui/Field";
import { toast } from "@/components/ui/toast";
import { errorMessage } from "@/lib/api";
import { EMAIL_RE, MOBILE_RE, loginIdBody } from "@/lib/format";

const KEYS = [["admin", "admins"]];

export function AdminsTab() {
  const { user: me } = useAuth();
  const list = useAdmins();
  const [name, setName] = useState("");
  const [id, setId] = useState("");
  const [err, setErr] = useState("");
  const [removing, setRemoving] = useState(null);
  const add = useAdminMutation((b) => adminApi.addAdmin({ name: b.name, ...loginIdBody(b.id) }), KEYS);
  const remove = useAdminMutation((uid) => adminApi.removeAdmin(uid), KEYS);
  const submit = (e) => {
    e.preventDefault();
    const v = id.trim();
    if (!EMAIL_RE.test(v) && !MOBILE_RE.test(v)) return setErr("Sahi email (ya 10 digit mobile) likhein");
    setErr("");
    add.mutate(
      { name: name.trim(), id: v },
      {
        onSuccess: () => {
          toast.success("Admin jod diya. Wo ab isi email se OTP login kar sakte hain.");
          setName("");
          setId("");
        },
        onError: (e2) => setErr(errorMessage(e2)),
      },
    );
  };
  return (
    <div>
      <PageHeader title="Admins" subtitle="Kaun admin panel khol sakta hai" />

      <Card className="mb-6 p-5">
        <h2 className="mb-3 flex items-center gap-2 font-bold">
          <UserPlus className="size-4 text-brand-600" /> Naya admin jodein
        </h2>
        <form onSubmit={submit} className="grid gap-3 sm:grid-cols-[1fr_1.4fr_auto] sm:items-start" noValidate>
          <Field>
            <TextInput maxLength={60} placeholder="Naam" value={name} onChange={(e) => setName(e.target.value)} />
          </Field>
          <Field error={err}>
            <TextInput
              maxLength={120}
              placeholder="Email (ya 10 digit mobile)"
              value={id}
              error={err}
              onChange={(e) => setId(e.target.value)}
            />
          </Field>
          <Button type="submit" loading={add.isPending}>
            Admin jodein
          </Button>
        </form>
      </Card>

      {list.isLoading ? (
        <ListSkeleton rows={2} />
      ) : list.isError ? (
        <ErrorState error={list.error} onRetry={() => list.refetch()} />
      ) : !list.data?.length ? (
        <EmptyState title="Koi admin nahi" />
      ) : (
        <Card className="divide-y divide-slate-100">
          {list.data.map((u) => (
            <div key={u.id} className="flex items-center gap-3 px-4 py-3">
              <span className="flex size-10 items-center justify-center rounded-full bg-brand-50 text-brand-600">
                <ShieldCheck className="size-5" />
              </span>
              <div className="min-w-0 flex-1">
                <p className="font-semibold">
                  {u.name || "Admin"} {u.id === me?.id && <Badge tone="blue">Aap</Badge>}
                </p>
                <p className="truncate text-sm text-slate-500">{u.email || u.mobile}</p>
              </div>
              {u.id !== me?.id && (
                <Button
                  size="sm"
                  variant="ghost"
                  className="text-red-600 hover:bg-red-50"
                  icon={<UserMinus className="size-3.5" />}
                  onClick={() => setRemoving(u)}
                >
                  Hatayein
                </Button>
              )}
            </div>
          ))}
        </Card>
      )}

      <ConfirmDialog
        open={!!removing}
        title="Admin hatayein?"
        text={`${removing?.name || removing?.email || removing?.mobile} ab admin panel nahi khol payenge.`}
        confirmLabel="Hatayein"
        danger
        loading={remove.isPending}
        onConfirm={() =>
          removing &&
          remove.mutate(removing.id, {
            onSuccess: () => {
              toast.success("Admin hata diya");
              setRemoving(null);
            },
            onError: (e) => toast.error(errorMessage(e)),
          })
        }
        onClose={() => setRemoving(null)}
      />
    </div>
  );
}
