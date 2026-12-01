import { useSearchParams } from "react-router-dom";
import { SearchX, X } from "lucide-react";
import { useAreas, useCategories, useSearch } from "./directoryApi";
import { SearchBar } from "./SearchBar";
import { BusinessCard } from "./BusinessCard";
import { GridSkeleton } from "@/components/ui/Skeleton";
import { EmptyState, ErrorState } from "@/components/ui/States";
import { Pagination } from "@/components/ui/Pagination";
import { Button } from "@/components/ui/Button";
import { PAGE_SIZE } from "@/lib/config";

export function BusinessesPage() {
  const [params, setParams] = useSearchParams();
  const q = params.get("q") ?? "";
  const category = params.get("category") ?? "";
  const areaIdRaw = params.get("areaId") ?? "";
  const areaId = Number(areaIdRaw) || undefined;
  const page = Math.max(0, Number(params.get("page")) || 0);
  const result = useSearch({ q, category, areaId, page, size: PAGE_SIZE });
  const cats = useCategories();
  const areas = useAreas();
  const catName = cats.data?.find((c) => c.slug === category)?.name;
  const areaName = areas.data?.find((a) => a.id === areaId)?.name;
  const hasFilters = !!(q || category || areaId);
  const update = (v) => {
    const p = new URLSearchParams();
    if (v.q) p.set("q", v.q);
    if (v.areaId) p.set("areaId", v.areaId);
    if (v.category) p.set("category", v.category);
    setParams(p);
  };
  const setPage = (n) => {
    const p = new URLSearchParams(params);
    if (n > 0) p.set("page", String(n));
    else p.delete("page");
    setParams(p);
    window.scrollTo({ top: 0, behavior: "smooth" });
  };
  const title = catName ?? (q ? `"${q}" ke results` : "Sab businesses");
  return (
    <div className="container-page py-8">
      <h1 className="text-2xl font-extrabold tracking-tight sm:text-3xl">{title}</h1>
      <p className="mt-1 text-sm text-slate-500">
        {areaName ? `${areaName}, ` : ""}Bhopal
        {result.data ? ` · ${result.data.totalItems} businesses mili` : ""}
      </p>

      <div className="mt-5">
        <SearchBar key={params.toString()} compact initial={{ q, areaId: areaIdRaw, category }} onSearch={update} />
      </div>

      {hasFilters && (
        <div className="mt-3 flex flex-wrap items-center gap-2 text-sm">
          {catName && <span className="rounded-full bg-brand-50 px-3 py-1 font-medium text-brand-700">{catName}</span>}
          {areaName && (
            <span className="rounded-full bg-accent-50 px-3 py-1 font-medium text-accent-700">{areaName}</span>
          )}
          {q && <span className="rounded-full bg-slate-100 px-3 py-1 font-medium text-slate-700">“{q}”</span>}
          <button
            onClick={() => setParams(new URLSearchParams())}
            className="flex items-center gap-1 font-semibold text-slate-500 hover:text-red-600"
          >
            <X className="size-4" /> Filters hatayein
          </button>
        </div>
      )}

      <div className="mt-6">
        {result.isLoading ? (
          <GridSkeleton count={6} />
        ) : result.isError ? (
          <ErrorState error={result.error} onRetry={() => result.refetch()} />
        ) : result.data && result.data.items.length > 0 ? (
          <div className={result.isPlaceholderData ? "opacity-60 transition-opacity" : ""}>
            <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
              {result.data.items.map((b) => (
                <BusinessCard key={b.id} b={b} />
              ))}
            </div>
            <Pagination page={result.data.page} totalPages={result.data.totalPages} onChange={setPage} />
          </div>
        ) : (
          <EmptyState
            icon={<SearchX className="size-6" />}
            title="Koi business nahi mili"
            text="Dusra keyword ya area try karein, ya filters hata dein."
            action={
              hasFilters ? (
                <Button variant="outline" onClick={() => setParams(new URLSearchParams())}>
                  Sab businesses dekhein
                </Button>
              ) : undefined
            }
          />
        )}
      </div>
    </div>
  );
}
