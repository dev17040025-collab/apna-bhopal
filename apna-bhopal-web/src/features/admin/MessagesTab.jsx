import { useState } from "react";
import { Mail, Reply, Trash2 } from "lucide-react";
import { adminApi, useAdminMutation, useMessages } from "./adminApi";
import { Button } from "@/components/ui/Button";
import { Card, PageHeader } from "@/components/ui/Card";
import { ListSkeleton } from "@/components/ui/Skeleton";
import { EmptyState, ErrorState } from "@/components/ui/States";
import { ConfirmDialog } from "@/components/ui/Modal";
import { toast } from "@/components/ui/toast";
import { errorMessage } from "@/lib/api";
import { formatDate } from "@/lib/format";

export function MessagesTab() {
  const list = useMessages();
  const [deleting, setDeleting] = useState(null);
  const remove = useAdminMutation((id) => adminApi.deleteMessage(id), [["admin", "messages"]]);
  return (
    <div>
      <PageHeader title="Contact Messages" subtitle="Website ke Contact form se aaye messages" />
      {list.isLoading ? (
        <ListSkeleton />
      ) : list.isError ? (
        <ErrorState error={list.error} onRetry={() => list.refetch()} />
      ) : !list.data?.length ? (
        <EmptyState icon={<Mail className="size-6" />} title="Inbox khali hai" />
      ) : (
        <div className="space-y-3">
          {list.data.map((m) => (
            <Card key={m.id} className="p-5">
              <div className="flex flex-wrap items-start justify-between gap-2">
                <div>
                  <p className="font-bold">{m.name}</p>
                  <a href={`mailto:${m.email}`} className="text-sm text-brand-700 hover:underline">
                    {m.email}
                  </a>
                </div>
                <span className="text-xs text-slate-400">{formatDate(m.createdAt)}</span>
              </div>
              <p className="mt-3 whitespace-pre-line text-sm text-slate-700">{m.message}</p>
              <div className="mt-3 flex gap-2">
                <a href={`mailto:${m.email}?subject=${encodeURIComponent("Re: Apna Bhopal")}`}>
                  <Button size="sm" variant="outline" icon={<Reply className="size-3.5" />}>
                    Reply
                  </Button>
                </a>
                <Button
                  size="sm"
                  variant="ghost"
                  className="text-red-600 hover:bg-red-50"
                  icon={<Trash2 className="size-3.5" />}
                  onClick={() => setDeleting(m)}
                >
                  Delete
                </Button>
              </div>
            </Card>
          ))}
        </div>
      )}
      <ConfirmDialog
        open={!!deleting}
        title="Message delete karein?"
        text={`${deleting?.name} ka message hat jayega.`}
        confirmLabel="Delete"
        danger
        loading={remove.isPending}
        onConfirm={() =>
          deleting &&
          remove.mutate(deleting.id, {
            onSuccess: () => {
              toast.success("Message delete ho gaya");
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
