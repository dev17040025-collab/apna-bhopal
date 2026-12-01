import { Link } from "react-router-dom";
import { MapPin } from "lucide-react";

export function Logo({ light }) {
  return (
    <Link to="/" className="flex items-center gap-2" aria-label="Apna Bhopal home">
      <span className="flex size-9 items-center justify-center rounded-xl bg-brand-600 text-white shadow-sm">
        <MapPin className="size-5" />
      </span>
      <span className="leading-none">
        <span
          className={
            light ? "block text-base font-extrabold text-white" : "block text-base font-extrabold text-brand-900"
          }
        >
          Apna
        </span>
        <span className="block text-base font-extrabold text-accent-500">Bhopal</span>
      </span>
    </Link>
  );
}
