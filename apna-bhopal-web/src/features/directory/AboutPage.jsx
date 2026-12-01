import { BadgeCheck, MapPin, ShieldCheck, Store } from "lucide-react";
import { Card, PageHeader } from "@/components/ui/Card";

const POINTS = [
  { Icon: MapPin, title: "Local first", text: "Sirf Bhopal ke businesses, area ke hisaab se." },
  { Icon: BadgeCheck, title: "Verified listings", text: "Har business admin approval ke baad hi live hoti hai." },
  { Icon: Store, title: "Owners ke liye free", text: "Apni dukaan ya service free mein list karein." },
  { Icon: ShieldCheck, title: "Safe login", text: "Password nahi, sirf OTP. Aapka data surakshit." },
];

export function AboutPage() {
  return (
    <div className="container-page py-8">
      <PageHeader title="About Apna Bhopal" subtitle="Bhopal ka apna local business directory" />
      <p className="max-w-3xl leading-relaxed text-slate-700">
        Apna Bhopal ek platform hai jahan Bhopal ke log apne aas-paas ke bharosemand shops, doctors, coaching, salons
        aur services aasani se dhoondh sakte hain, aur business owners apni pehchaan online bana sakte hain. Customers
        reviews likh kar dusron ki madad karte hain.
      </p>
      <div className="mt-8 grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
        {POINTS.map(({ Icon, title, text }) => (
          <Card key={title} className="p-5">
            <Icon className="size-7 text-brand-600" />
            <h3 className="mt-3 font-bold">{title}</h3>
            <p className="mt-1 text-sm text-slate-500">{text}</p>
          </Card>
        ))}
      </div>
    </div>
  );
}
