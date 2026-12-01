import { Link } from "react-router-dom";
import { ArrowRight, BadgeCheck, Search, Store } from "lucide-react";
import { useCategories, useHome } from "./directoryApi";
import { SearchBar } from "./SearchBar";
import { BannerCarousel } from "./BannerCarousel";
import { CategoryGrid } from "./CategoryGrid";
import { BusinessCard } from "./BusinessCard";
import { GridSkeleton } from "@/components/ui/Skeleton";
import { EmptyState, ErrorState } from "@/components/ui/States";
import { Button } from "@/components/ui/Button";

function Section({ title, link, children }) {
  return (
    <section className="container-page mt-12">
      <div className="mb-4 flex items-end justify-between">
        <h2 className="text-xl font-extrabold tracking-tight text-slate-900 sm:text-2xl">{title}</h2>
        {link && (
          <Link to={link} className="flex items-center gap-1 text-sm font-semibold text-brand-700 hover:underline">
            Sab dekhein <ArrowRight className="size-4" />
          </Link>
        )}
      </div>
      {children}
    </section>
  );
}

function BusinessGrid({ items }) {
  return (
    <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
      {items.map((b) => (
        <BusinessCard key={b.id} b={b} />
      ))}
    </div>
  );
}

export function HomePage() {
  const home = useHome();
  const cats = useCategories();
  return (
    <>
      {/* Hero */}
      <section className="relative overflow-hidden bg-gradient-to-br from-brand-900 via-brand-700 to-brand-500 pb-16 pt-14 sm:pb-20 sm:pt-20">
        <div className="absolute -right-32 -top-32 size-[28rem] rounded-full bg-accent-500/25 blur-3xl" />
        <div className="absolute -bottom-40 -left-20 size-96 rounded-full bg-brand-300/20 blur-3xl" />
        <div className="container-page relative">
          <p className="mb-3 inline-flex items-center gap-1.5 rounded-full bg-white/10 px-3 py-1 text-xs font-semibold text-brand-100 ring-1 ring-white/20">
            <BadgeCheck className="size-4 text-accent-200" /> Verified local businesses
          </p>
          <h1 className="max-w-2xl text-3xl font-extrabold leading-tight tracking-tight text-white sm:text-5xl">
            Bhopal ka har Business, <span className="text-accent-200">Ek jagah.</span>
          </h1>
          <p className="mt-3 max-w-xl text-base text-brand-100 sm:text-lg">
            Doctors, dukaan, salon, coaching, repair: apne area ke bharosemand businesses dhoondhein.
          </p>
          <div className="mt-8 max-w-4xl">
            <SearchBar />
          </div>
        </div>
      </section>

      {home.isError ? (
        <div className="container-page mt-10">
          <ErrorState error={home.error} onRetry={() => home.refetch()} />
        </div>
      ) : (
        <>
          {home.data && home.data.banners.length > 0 && (
            <section className="container-page -mt-8 relative">
              <BannerCarousel banners={home.data.banners} />
            </section>
          )}

          <Section title="Categories" link="/categories">
            <CategoryGrid items={cats.data} loading={cats.isLoading} limit={12} />
          </Section>

          <Section title="⭐ Featured businesses" link="/businesses">
            {home.isLoading ? (
              <GridSkeleton count={3} />
            ) : home.data && home.data.featured.length > 0 ? (
              <BusinessGrid items={home.data.featured} />
            ) : (
              <EmptyState
                title="Abhi koi featured business nahi"
                text="Jald hi yahan top businesses dikhenge."
                icon={<Search className="size-6" />}
              />
            )}
          </Section>

          <Section title="Naye businesses" link="/businesses">
            {home.isLoading ? (
              <GridSkeleton count={6} />
            ) : home.data && home.data.latest.length > 0 ? (
              <BusinessGrid items={home.data.latest} />
            ) : (
              <EmptyState
                title="Abhi koi business live nahi"
                text="Pehli business aap jodiye!"
                action={
                  <Link to="/owner/new">
                    <Button variant="accent">Business jodein</Button>
                  </Link>
                }
              />
            )}
          </Section>
        </>
      )}

      {/* Owner CTA */}
      <section className="container-page mt-14">
        <div className="flex flex-col items-start gap-4 rounded-3xl bg-gradient-to-r from-accent-500 to-accent-600 p-8 text-white shadow-lg sm:flex-row sm:items-center sm:justify-between">
          <div className="flex items-center gap-4">
            <span className="hidden size-14 items-center justify-center rounded-2xl bg-white/20 sm:flex">
              <Store className="size-7" />
            </span>
            <div>
              <h2 className="text-xl font-extrabold sm:text-2xl">Apni business free mein listed karein</h2>
              <p className="text-sm text-accent-100">
                Hazaron Bhopal-walon tak pahunchein. Approval ke baad turant live.
              </p>
            </div>
          </div>
          <Link to="/owner/new">
            <Button className="bg-white text-accent-700 hover:bg-accent-50" size="lg">
              Abhi shuru karein
            </Button>
          </Link>
        </div>
      </section>
    </>
  );
}
