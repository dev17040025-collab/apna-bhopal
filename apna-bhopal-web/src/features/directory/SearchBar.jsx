import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { LayoutGrid, MapPin, Search } from "lucide-react";
import { useAreas, useCategories } from "./directoryApi";
import { Button } from "@/components/ui/Button";
import { CITY } from "@/lib/config";

/** City · area · category · keyword search. Navigates to /businesses unless onSearch is given. */
export function SearchBar({ initial, onSearch, compact }) {
  const navigate = useNavigate();
  const areas = useAreas();
  const cats = useCategories();
  const [q, setQ] = useState(initial?.q ?? "");
  const [areaId, setAreaId] = useState(initial?.areaId ?? "");
  const [category, setCategory] = useState(initial?.category ?? "");
  const submit = (e) => {
    e.preventDefault();
    const v = { q: q.trim(), areaId, category };
    if (onSearch) return onSearch(v);
    const p = new URLSearchParams();
    if (v.q) p.set("q", v.q);
    if (v.areaId) p.set("areaId", v.areaId);
    if (v.category) p.set("category", v.category);
    navigate(`/businesses${p.toString() ? "?" + p : ""}`);
  };
  const sel =
    "h-11 w-full appearance-none rounded-xl border-0 bg-slate-50 pl-9 pr-3 text-sm font-medium text-slate-700 focus:outline-none focus:ring-2 focus:ring-brand-500/40";
  return (
    <form
      onSubmit={submit}
      className={
        compact
          ? "grid gap-2 rounded-2xl border border-slate-200 bg-white p-2 shadow-sm md:grid-cols-[1fr_1fr_2fr_auto]"
          : "grid gap-2 rounded-2xl bg-white p-2 shadow-2xl md:grid-cols-[1fr_1fr_2fr_auto]"
      }
      role="search"
    >
      <div className="relative">
        <MapPin className="pointer-events-none absolute left-3 top-1/2 size-4 -translate-y-1/2 text-accent-500" />
        <select className={sel} value={areaId} onChange={(e) => setAreaId(e.target.value)} aria-label="Area">
          <option value="">Poora {CITY.name}</option>
          {areas.data?.map((a) => (
            <option key={a.id} value={a.id}>
              {a.name}
            </option>
          ))}
        </select>
      </div>
      <div className="relative">
        <LayoutGrid className="pointer-events-none absolute left-3 top-1/2 size-4 -translate-y-1/2 text-brand-500" />
        <select className={sel} value={category} onChange={(e) => setCategory(e.target.value)} aria-label="Category">
          <option value="">Sab categories</option>
          {cats.data?.map((c) => (
            <option key={c.id} value={c.slug}>
              {c.icon ? `${c.icon} ` : ""}
              {c.name}
            </option>
          ))}
        </select>
      </div>
      <div className="relative">
        <Search className="pointer-events-none absolute left-3 top-1/2 size-4 -translate-y-1/2 text-slate-400" />
        <input
          className={sel}
          placeholder="Kya dhoondh rahe hain? (jaise: doctor, bakery)"
          value={q}
          maxLength={80}
          onChange={(e) => setQ(e.target.value)}
          aria-label="Keyword"
        />
      </div>
      <Button type="submit" size="lg" className="h-11 rounded-xl" icon={<Search className="size-4" />}>
        Search
      </Button>
    </form>
  );
}
