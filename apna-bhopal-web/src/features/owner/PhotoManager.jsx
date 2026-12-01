import { useEffect, useRef, useState } from "react";
import { ImagePlus, Loader2, Trash2, Upload, X } from "lucide-react";
import { useAddPhoto, useDeletePhoto } from "./ownerApi";
import { Button } from "@/components/ui/Button";
import { ConfirmDialog } from "@/components/ui/Modal";
import { toast } from "@/components/ui/toast";
import { errorMessage } from "@/lib/api";
import { shrinkImage } from "@/lib/image";
import { MAX_PHOTOS } from "@/lib/config";

/** Pick photos -> local preview -> upload one by one. Shows saved photos with delete. */
export function PhotoManager({ business }) {
  const inputRef = useRef(null);
  const [pending, setPending] = useState([]);
  const [uploading, setUploading] = useState(false);
  const [toDelete, setToDelete] = useState(null);
  const add = useAddPhoto();
  const del = useDeletePhoto();
  const saved = business.photos;
  const slotsLeft = MAX_PHOTOS - saved.length - pending.length;
  // Free preview URLs when leaving the page.
  const pendingRef = useRef([]);
  pendingRef.current = pending;
  useEffect(() => () => pendingRef.current.forEach((p) => URL.revokeObjectURL(p.preview)), []);
  const pick = async (files) => {
    if (!files) return;
    const list = Array.from(files).slice(0, Math.max(0, slotsLeft));
    if (files.length > list.length) toast.info(`Ek business mein zyada se zyada ${MAX_PHOTOS} photos`);
    const next = [];
    for (const f of list) {
      try {
        const blob = await shrinkImage(f);
        next.push({ key: `${f.name}-${f.lastModified}-${Math.random()}`, blob, preview: URL.createObjectURL(blob) });
      } catch (e) {
        toast.error(errorMessage(e));
      }
    }
    setPending((p) => [...p, ...next]);
    if (inputRef.current) inputRef.current.value = "";
  };
  const removePending = (key) =>
    setPending((p) => {
      const item = p.find((x) => x.key === key);
      if (item) URL.revokeObjectURL(item.preview);
      return p.filter((x) => x.key !== key);
    });
  const uploadAll = async () => {
    setUploading(true);
    let ok = 0;
    for (const p of pending) {
      try {
        await add.mutateAsync({ id: business.id, file: p.blob });
        URL.revokeObjectURL(p.preview);
        setPending((list) => list.filter((x) => x.key !== p.key));
        ok++;
      } catch (e) {
        toast.error(errorMessage(e));
        break;
      }
    }
    setUploading(false);
    if (ok) toast.success(`${ok} photo upload ho gayi`);
  };
  const confirmDelete = () => {
    if (!toDelete) return;
    del.mutate(
      { id: business.id, photoId: toDelete.id },
      {
        onSuccess: () => {
          toast.success("Photo hata di");
          setToDelete(null);
        },
        onError: (e) => toast.error(errorMessage(e)),
      },
    );
  };
  return (
    <div>
      <p className="text-sm text-slate-500">
        Achhi photos se zyada customers aate hain. {saved.length}/{MAX_PHOTOS} photos saved. Pehli photo cover photo
        banegi.
      </p>

      <div className="mt-4 grid grid-cols-2 gap-3 sm:grid-cols-3 lg:grid-cols-5">
        {saved.map((p, i) => (
          <div key={p.id} className="group relative aspect-square overflow-hidden rounded-xl border border-slate-200">
            <img src={p.url} alt="" className="size-full object-cover" />
            {i === 0 && (
              <span className="absolute left-2 top-2 rounded-full bg-brand-600 px-2 py-0.5 text-[10px] font-bold text-white">
                COVER
              </span>
            )}
            <button
              onClick={() => setToDelete(p)}
              className="absolute right-2 top-2 rounded-full bg-white/90 p-1.5 text-red-600 shadow sm:opacity-0 sm:group-hover:opacity-100"
              aria-label="Photo hatayein"
            >
              <Trash2 className="size-4" />
            </button>
          </div>
        ))}
        {pending.map((p) => (
          <div
            key={p.key}
            className="relative aspect-square overflow-hidden rounded-xl border-2 border-dashed border-brand-300"
          >
            <img src={p.preview} alt="" className="size-full object-cover opacity-80" />
            <span className="absolute bottom-2 left-2 rounded-full bg-amber-500 px-2 py-0.5 text-[10px] font-bold text-white">
              UPLOAD BAAKI
            </span>
            {!uploading && (
              <button
                onClick={() => removePending(p.key)}
                className="absolute right-2 top-2 rounded-full bg-white/90 p-1 shadow"
                aria-label="Hatayein"
              >
                <X className="size-4" />
              </button>
            )}
          </div>
        ))}
        {slotsLeft > 0 && (
          <button
            onClick={() => inputRef.current?.click()}
            className="flex aspect-square flex-col items-center justify-center gap-1 rounded-xl border-2 border-dashed border-slate-300 text-slate-500 transition-colors hover:border-brand-400 hover:bg-brand-50 hover:text-brand-700"
          >
            <ImagePlus className="size-7" />
            <span className="text-xs font-semibold">Photo jodein</span>
          </button>
        )}
      </div>

      <input
        ref={inputRef}
        type="file"
        accept="image/jpeg,image/png,image/webp"
        multiple
        hidden
        onChange={(e) => pick(e.target.files)}
      />

      {pending.length > 0 && (
        <Button
          className="mt-4"
          onClick={uploadAll}
          loading={uploading}
          icon={uploading ? <Loader2 className="size-4 animate-spin" /> : <Upload className="size-4" />}
        >
          {pending.length} photo upload karein
        </Button>
      )}

      <ConfirmDialog
        open={!!toDelete}
        title="Photo hatayein?"
        text="Ye photo business se hamesha ke liye hat jayegi."
        confirmLabel="Haan, hatayein"
        danger
        loading={del.isPending}
        onConfirm={confirmDelete}
        onClose={() => setToDelete(null)}
      />
    </div>
  );
}
