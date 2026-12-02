import { useState } from "react";
import { CheckCircle2, Mail, Phone, Send } from "lucide-react";
import { useContact } from "./directoryApi";
import { Button } from "@/components/ui/Button";
import { Field, TextArea, TextInput } from "@/components/ui/Field";
import { Card, PageHeader } from "@/components/ui/Card";
import { toast } from "@/components/ui/toast";
import { errorMessage } from "@/lib/api";
import { EMAIL_RE } from "@/lib/format";
import { SITE } from "@/lib/config";

export function ContactPage() {
  const contact = useContact();
  const [form, setForm] = useState({ name: "", email: "", message: "" });
  const [errors, setErrors] = useState({});
  const [sent, setSent] = useState(false);
  const set = (k) => (e) => setForm((f) => ({ ...f, [k]: e.target.value }));
  const submit = (e) => {
    e.preventDefault();
    const er = {};
    if (form.name.trim().length < 2) er.name = "Apna naam likhein";
    if (!EMAIL_RE.test(form.email.trim())) er.email = "Sahi email likhein";
    if (form.message.trim().length < 10) er.message = "Kam se kam 10 akshar ka message likhein";
    setErrors(er);
    if (Object.keys(er).length) return;
    contact.mutate(
      { name: form.name.trim(), email: form.email.trim(), message: form.message.trim() },
      {
        onSuccess: () => {
          setSent(true);
          toast.success("Message bhej diya, shukriya!");
        },
        onError: (err) => toast.error(errorMessage(err)),
      },
    );
  };
  return (
    <div className="container-page py-8">
      <PageHeader title="Contact Us" subtitle="Koi sawaal, sujhav ya shikayat? Hume likhiye." />
      <div className="grid gap-6 lg:grid-cols-[1fr_320px]">
        <Card className="p-6">
          {sent ? (
            <div className="py-10 text-center">
              <CheckCircle2 className="mx-auto size-12 text-emerald-500" />
              <h2 className="mt-3 text-xl font-bold">Message mil gaya!</h2>
              <p className="mt-1 text-sm text-slate-500">Hum jald hi aapke email par jawab denge.</p>
              <Button
                variant="outline"
                className="mt-5"
                onClick={() => {
                  setSent(false);
                  setForm({ name: "", email: "", message: "" });
                }}
              >
                Ek aur message bhejein
              </Button>
            </div>
          ) : (
            <form onSubmit={submit} noValidate className="space-y-4">
              <div className="grid gap-4 sm:grid-cols-2">
                <Field label="Naam" required error={errors.name}>
                  <TextInput
                    maxLength={80}
                    value={form.name}
                    onChange={set("name")}
                    error={errors.name}
                    placeholder="Aapka naam"
                  />
                </Field>
                <Field label="Email" required error={errors.email}>
                  <TextInput
                    type="email"
                    maxLength={120}
                    value={form.email}
                    onChange={set("email")}
                    error={errors.email}
                    placeholder="aapka@gmail.com"
                  />
                </Field>
              </div>
              <Field label="Message" required error={errors.message}>
                <TextArea
                  maxLength={1000}
                  value={form.message}
                  onChange={set("message")}
                  error={errors.message}
                  placeholder="Apna message likhein"
                />
              </Field>
              <Button type="submit" loading={contact.isPending} icon={<Send className="size-4" />}>
                Message bhejein
              </Button>
            </form>
          )}
        </Card>
        <Card className="h-fit space-y-4 p-6 text-sm">
          <div className="flex items-center gap-3">
            <span className="flex size-10 items-center justify-center rounded-full bg-brand-50 text-brand-600">
              <Phone className="size-5" />
            </span>
            <div>
              <p className="font-semibold">Phone</p>
              <p className="text-slate-600">{SITE.phone}</p>
            </div>
          </div>
          <div className="flex items-center gap-3">
            <span className="flex size-10 items-center justify-center rounded-full bg-accent-50 text-accent-600">
              <Mail className="size-5" />
            </span>
            <div>
              <p className="font-semibold">Email</p>
              <a className="text-brand-700 hover:underline" href={`mailto:${SITE.email}`}>
                {SITE.email}
              </a>
            </div>
          </div>
        </Card>
      </div>
    </div>
  );
}
