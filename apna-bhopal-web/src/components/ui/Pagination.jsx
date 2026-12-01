import { ChevronLeft, ChevronRight } from "lucide-react";
import { Button } from "./Button";

/** page is 0-based (Spring Data). */
export function Pagination({ page, totalPages, onChange }) {
  if (totalPages <= 1) return null;
  return (
    <nav className="mt-8 flex items-center justify-center gap-3" aria-label="Pagination">
      <Button
        variant="outline"
        size="sm"
        icon={<ChevronLeft className="size-4" />}
        disabled={page <= 0}
        onClick={() => onChange(page - 1)}
      >
        Pichla
      </Button>
      <span className="text-sm font-medium text-slate-600">
        Page {page + 1} / {totalPages}
      </span>
      <Button variant="outline" size="sm" disabled={page >= totalPages - 1} onClick={() => onChange(page + 1)}>
        Agla <ChevronRight className="size-4" />
      </Button>
    </nav>
  );
}
