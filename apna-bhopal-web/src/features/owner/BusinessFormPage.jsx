import { useEffect, useState } from "react";
import { Link, useNavigate, useParams, useSearchParams } from "react-router-dom";
import { ArrowLeft, ArrowRight, Check, Info } from "lucide-react";
import { useCreateBusiness, useMyBusiness, useUpdateBusiness } from "./ownerApi";
import { PhotoManager } from "./PhotoManager";
import { useAreas, useCategories } from "@/features/directory/directoryApi";
import { Button } from "@/components/ui/Button";
import { Field, Select, TextArea, TextInput } from "@/components/ui/Field";
import { Card } from "@/components/ui/Card";
import { StatusBadge } from "@/components/ui/Badge";
import { Skeleton } from "@/components/ui/Skeleton";
import { ErrorState } from "@/components/ui/States";
import { toast } from "@/components/ui/toast";
import { errorMessage } from "@/lib/api";
import { MOBILE_RE } from "@/lib/format";
import { cn } from "@/lib/cn";

const OTHER = "other";

const STEPS = ["Basic info", "Contact & location", "Photos"];

const EMPTY = {
  name: "",
  category: "",
  customCategory: "",
  description: "",
  phone: "",
  whatsapp: "",
  areaId: "",
  address: "",
  timing: "",
};

function fromBusiness(b) {
  return {
    name: b.name,
    category: b.categoryId ? String(b.categoryId) : OTHER,
    customCategory: b.customCategory ?? "",
    description: b.description,
    phone: b.phone,
    whatsapp: b.whatsapp ?? "",
    areaId: String(b.areaId),
    address: b.address ?? "",
    timing: b.timing ?? "",
  };
}

function toRequest(f) {
  const other = f.category === OTHER;
  return {
    name: f.name.trim(),
    categoryId: other ? null : Number(f.category),
    customCategory: other ? f.customCategory.trim() : null,
    description: f.description.trim(),
    phone: f.phone.trim(),
    whatsapp: f.whatsapp.trim() || null,
    areaId: Number(f.areaId) || null,
    address: f.address.trim() || null,
    timing: f.timing.trim() || null,
  };
}

/** Same rules as BusinessService.apply() on the backend. */
function validate(step, f) {
  const e = {};
  if (step === 0) {
    if (f.name.trim().length < 2) e.name = "Business ka naam likhein";
    if (!f.category) e.category = "Category chunein";
    if (f.category === OTHER && !f.customCategory.trim()) e.customCategory = "Apni category likhein";
    if (f.description.trim().length < 15) e.description = "Kam se kam 15 akshar ka description likhein";
  }
  if (step === 1) {
    if (!MOBILE_RE.test(f.phone.trim())) e.phone = "Sahi 10 digit ka mobile number likhein";
    if (f.whatsapp.trim() && !MOBILE_RE.test(f.whatsapp.trim()))
      e.whatsapp = "Sahi 10 digit ka WhatsApp number likhein";
    if (!f.areaId) e.areaId = "Area chunein";
  }
  return e;
}

function Stepper({ step, canPhotos, onPick }) {
  return (
    <ol className="mb-6 flex items-center gap-2">
      {STEPS.map((label, i) => {
        const done = i < step;
        const active = i === step;
        const clickable = i < 2 || canPhotos;
        return (
          <li key={label} className="flex flex-1 items-center gap-2">
            <button
              type="button"
              disabled={!clickable}
              onClick={() => onPick(i)}
              className={cn("flex items-center gap-2 text-left", !clickable && "cursor-not-allowed opacity-50")}
            >
              <span
                className={cn(
                  "flex size-8 shrink-0 items-center justify-center rounded-full text-sm font-bold",
                  active
                    ? "bg-brand-600 text-white"
                    : done
                      ? "bg-emerald-500 text-white"
                      : "bg-slate-200 text-slate-500",
                )}
              >
                {done ? <Check className="size-4" /> : i + 1}
              </span>
              <span
                className={cn("hidden text-sm font-semibold sm:block", active ? "text-slate-900" : "text-slate-500")}
              >
                {label}
              </span>
            </button>
            {i < STEPS.length - 1 && <span className="h-0.5 flex-1 rounded bg-slate-200" />}
          </li>
        );
      })}
    </ol>
  );
}

export function BusinessFormPage() {
  const { id: idParam } = useParams();
  const id = idParam ? Number(idParam) : undefined;
  const [params, setParams] = useSearchParams();
  const navigate = useNavigate();
  const step = Math.min(2, Math.max(0, (Number(params.get("step")) || 1) - 1));
  const existing = useMyBusiness(id);
  const cats = useCategories();
  const areas = useAreas();
  const create = useCreateBusiness();
  const update = useUpdateBusiness();
  const [form, setForm] = useState(EMPTY);
  const [errors, setErrors] = useState({});
  const [loaded, setLoaded] = useState(!id);
  useEffect(() => {
    if (existing.data && !loaded) {
      setForm(fromBusiness(existing.data));
      setLoaded(true);
    }
  }, [existing.data, loaded]);
  const setStep = (s) => {
    const p = new URLSearchParams(params);
    p.set("step", String(s + 1));
    setParams(p, { replace: true });
    window.scrollTo({ top: 0, behavior: "smooth" });
  };
  const set = (k) => (e) => {
    const v = k === "phone" || k === "whatsapp" ? e.target.value.replace(/\D/g, "").slice(0, 10) : e.target.value;
    setForm((f) => ({ ...f, [k]: v }));
    if (errors[k]) setErrors((er) => ({ ...er, [k]: "" }));
  };
  const next = () => {
    const e = validate(step, form);
    setErrors(e);
    if (Object.keys(e).length === 0) setStep(step + 1);
  };
  const save = () => {
    const e = { ...validate(0, form), ...validate(1, form) };
    setErrors(e);
    if (Object.keys(e).length) {
      if (Object.keys(validate(0, form)).length) setStep(0);
      return;
    }
    const body = toRequest(form);
    const opts = {
      onSuccess: (b) => {
        toast.success(
          id ? "Changes save ho gaye. Admin dobara review karenge." : "Business save ho gayi! Ab photos jodein.",
        );
        navigate(`/owner/edit/${b.id}?step=3`, { replace: true });
      },
      onError: (err) => toast.error(errorMessage(err)),
    };
    if (id) update.mutate({ id, body }, opts);
    else create.mutate(body, opts);
  };
  if (id && existing.isLoading) {
    return (
      <div className="container-page max-w-3xl py-8">
        <Skeleton className="h-96" />
      </div>
    );
  }
  if (id && existing.isError) {
    return (
      <div className="container-page max-w-3xl py-8">
        <ErrorState error={existing.error} onRetry={() => existing.refetch()} />
      </div>
    );
  }
  const business = existing.data;
  const saving = create.isPending || update.isPending;
  return (
    <div className="container-page max-w-3xl py-8">
      <Link
        to="/owner"
        className="mb-4 inline-flex items-center gap-1 text-sm font-semibold text-slate-500 hover:text-brand-700"
      >
        <ArrowLeft className="size-4" /> Meri businesses
      </Link>
      <div className="mb-6 flex flex-wrap items-center gap-3">
        <h1 className="text-2xl font-extrabold tracking-tight sm:text-3xl">
          {id ? "Business edit karein" : "Nayi business jodein"}
        </h1>
        {business && <StatusBadge status={business.status} />}
      </div>

      <Stepper step={step} canPhotos={!!id} onPick={(s) => (s === 2 && !id ? undefined : setStep(s))} />

      <Card className="p-5 sm:p-7">
        {step === 0 && (
          <div className="space-y-5">
            <Field label="Business ka naam" required error={errors.name}>
              <TextInput
                maxLength={120}
                value={form.name}
                onChange={set("name")}
                error={errors.name}
                placeholder="Jaise: Sharma Medical Store"
              />
            </Field>
            <div className="grid gap-5 sm:grid-cols-2">
              <Field label="Category" required error={errors.category}>
                <Select value={form.category} onChange={set("category")} error={errors.category}>
                  <option value="">Category chunein</option>
                  {cats.data?.map((c) => (
                    <option key={c.id} value={c.id}>
                      {c.icon ? `${c.icon} ` : ""}
                      {c.name}
                    </option>
                  ))}
                  <option value={OTHER}>Other (apni likhein)</option>
                </Select>
              </Field>
              {form.category === OTHER && (
                <Field label="Apni category" required error={errors.customCategory}>
                  <TextInput
                    maxLength={80}
                    value={form.customCategory}
                    onChange={set("customCategory")}
                    error={errors.customCategory}
                    placeholder="Jaise: Pet Shop"
                  />
                </Field>
              )}
            </div>
            <Field
              label="Description"
              required
              error={errors.description}
              hint={`${form.description.trim().length}/2000 · Kya bechte hain, kya services dete hain`}
            >
              <TextArea
                maxLength={2000}
                value={form.description}
                onChange={set("description")}
                error={errors.description}
                placeholder="Apni business ke baare mein likhein"
              />
            </Field>
          </div>
        )}

        {step === 1 && (
          <div className="space-y-5">
            <div className="grid gap-5 sm:grid-cols-2">
              <Field label="Mobile number" required error={errors.phone}>
                <TextInput
                  inputMode="numeric"
                  value={form.phone}
                  onChange={set("phone")}
                  error={errors.phone}
                  placeholder="10 digit"
                />
              </Field>
              <Field label="WhatsApp number" error={errors.whatsapp} hint="Khali chhodne par mobile wala hi use hoga">
                <TextInput
                  inputMode="numeric"
                  value={form.whatsapp}
                  onChange={set("whatsapp")}
                  error={errors.whatsapp}
                  placeholder="10 digit (optional)"
                />
              </Field>
            </div>
            <Field label="Area" required error={errors.areaId}>
              <Select value={form.areaId} onChange={set("areaId")} error={errors.areaId}>
                <option value="">Area chunein</option>
                {areas.data?.map((a) => (
                  <option key={a.id} value={a.id}>
                    {a.name}
                  </option>
                ))}
              </Select>
            </Field>
            <Field label="Address">
              <TextInput
                maxLength={255}
                value={form.address}
                onChange={set("address")}
                placeholder="Shop no., gali, landmark (optional)"
              />
            </Field>
            <Field label="Timing">
              <TextInput
                maxLength={100}
                value={form.timing}
                onChange={set("timing")}
                placeholder="Jaise: Mon-Sat 10am - 8pm (optional)"
              />
            </Field>
            {id && business?.status === "LIVE" && (
              <p className="flex items-start gap-2 rounded-lg bg-amber-50 p-3 text-sm text-amber-800">
                <Info className="mt-0.5 size-4 shrink-0" /> Save karne par business dobara admin review mein jayegi
                (Pending), approve hone tak public mein nahi dikhegi.
              </p>
            )}
          </div>
        )}

        {step === 2 &&
          (business ? (
            <PhotoManager business={business} />
          ) : (
            <p className="text-sm text-slate-500">Pehle business save karein, phir photos jod sakte hain.</p>
          ))}

        <div className="mt-8 flex flex-wrap justify-between gap-3 border-t border-slate-100 pt-5">
          {step > 0 ? (
            <Button variant="outline" icon={<ArrowLeft className="size-4" />} onClick={() => setStep(step - 1)}>
              Pichla
            </Button>
          ) : (
            <span />
          )}
          {step === 0 && (
            <Button onClick={next}>
              Aage <ArrowRight className="size-4" />
            </Button>
          )}
          {step === 1 && (
            <Button variant="accent" loading={saving} onClick={save}>
              {id ? "Save karein" : "Save karke photos jodein"}
            </Button>
          )}
          {step === 2 && (
            <Button variant="success" icon={<Check className="size-4" />} onClick={() => navigate("/owner")}>
              Ho gaya
            </Button>
          )}
        </div>
      </Card>
    </div>
  );
}
