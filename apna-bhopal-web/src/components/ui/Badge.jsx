import { BadgeCheck, Clock, Star, XCircle } from "lucide-react";
import { cn } from "@/lib/cn";

const TONE = {
  slate: "bg-slate-100 text-slate-700",
  green: "bg-emerald-50 text-emerald-700 ring-emerald-200",
  amber: "bg-amber-50 text-amber-800 ring-amber-200",
  red: "bg-red-50 text-red-700 ring-red-200",
  blue: "bg-brand-50 text-brand-700 ring-brand-200",
  orange: "bg-accent-50 text-accent-700 ring-accent-200",
};

export function Badge({ tone = "slate", children, className }) {
  return (
    <span
      className={cn(
        "inline-flex items-center gap-1 rounded-full px-2 py-0.5 text-xs font-semibold ring-1 ring-inset ring-transparent",
        TONE[tone],
        className,
      )}
    >
      {children}
    </span>
  );
}

const STATUS = {
  PENDING: { tone: "amber", label: "Pending review", Icon: Clock },
  LIVE: { tone: "green", label: "Approved · Live", Icon: BadgeCheck },
  REJECTED: { tone: "red", label: "Rejected", Icon: XCircle },
};

export function StatusBadge({ status }) {
  const s = STATUS[status];
  return (
    <Badge tone={s.tone}>
      <s.Icon className="size-3.5" /> {s.label}
    </Badge>
  );
}

export function VerifiedBadge({ compact }) {
  return (
    <Badge tone="blue">
      <BadgeCheck className="size-3.5" /> {compact ? "" : "Verified"}
    </Badge>
  );
}

export function FeaturedBadge() {
  return (
    <Badge tone="orange">
      <Star className="size-3.5 fill-current" /> Featured
    </Badge>
  );
}
