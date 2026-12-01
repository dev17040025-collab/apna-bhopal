import { useCategories } from "./directoryApi";
import { CategoryGrid } from "./CategoryGrid";
import { ErrorState } from "@/components/ui/States";
import { PageHeader } from "@/components/ui/Card";

export function CategoriesPage() {
  const cats = useCategories();
  return (
    <div className="container-page py-8">
      <PageHeader title="Categories" subtitle="Apni zaroorat ki category chunein" />
      {cats.isError ? (
        <ErrorState error={cats.error} onRetry={() => cats.refetch()} />
      ) : (
        <CategoryGrid items={cats.data} loading={cats.isLoading} />
      )}
    </div>
  );
}
