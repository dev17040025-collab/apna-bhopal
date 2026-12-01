import { Link, useParams } from "react-router-dom";
import { ArrowLeft, Clock, MapPin, MessageCircle, Navigation, Phone } from "lucide-react";
import { useBusiness } from "./directoryApi";
import { PhotoGallery } from "./PhotoGallery";
import { RatingPill } from "./RatingPill";
import { ReviewsSection } from "@/features/reviews/ReviewsSection";
import { FeaturedBadge, VerifiedBadge } from "@/components/ui/Badge";
import { Card } from "@/components/ui/Card";
import { Skeleton } from "@/components/ui/Skeleton";
import { EmptyState } from "@/components/ui/States";
import { Button } from "@/components/ui/Button";
import { categoryLabel, mapsLink, whatsappLink } from "@/lib/format";

export function BusinessDetailPage() {
  const { slug = "" } = useParams();
  const { data: b, isLoading, isError } = useBusiness(slug);
  if (isLoading) {
    return (
      <div className="container-page grid gap-6 py-8 lg:grid-cols-[1fr_340px]">
        <Skeleton className="aspect-[16/9]" />
        <Skeleton className="h-72" />
      </div>
    );
  }
  if (isError || !b) {
    return (
      <div className="container-page py-16">
        <EmptyState
          title="Ye business nahi mili"
          text="Ho sakta hai ye abhi review mein ho ya hata di gayi ho."
          action={
            <Link to="/businesses">
              <Button variant="outline">Sab businesses dekhein</Button>
            </Link>
          }
        />
      </div>
    );
  }
  const wa = b.whatsapp || b.phone;
  return (
    <div className="container-page py-6">
      <Link
        to="/businesses"
        className="mb-4 inline-flex items-center gap-1 text-sm font-semibold text-slate-500 hover:text-brand-700"
      >
        <ArrowLeft className="size-4" /> Sab businesses
      </Link>

      <div className="grid gap-6 lg:grid-cols-[1fr_340px]">
        <div>
          <PhotoGallery photos={b.photos} name={b.name} />

          <div className="mt-5">
            <div className="flex flex-wrap items-center gap-2">
              <span className="text-sm font-semibold text-accent-600">{categoryLabel(b)}</span>
              {b.verified && <VerifiedBadge />}
              {b.featured && <FeaturedBadge />}
            </div>
            <h1 className="mt-1 text-2xl font-extrabold tracking-tight sm:text-3xl">{b.name}</h1>
            <div className="mt-2 flex flex-wrap items-center gap-3 text-sm text-slate-500">
              <RatingPill slug={b.slug} />
              <span className="flex items-center gap-1">
                <MapPin className="size-4" /> {b.area}, {b.city}
              </span>
            </div>
            <h2 className="mt-6 text-lg font-bold">About</h2>
            <p className="mt-2 whitespace-pre-line leading-relaxed text-slate-700">{b.description}</p>
          </div>
        </div>

        <aside className="lg:sticky lg:top-20 lg:h-fit">
          <Card className="p-5">
            <div className="grid grid-cols-2 gap-2">
              <a href={`tel:${b.phone}`}>
                <Button block icon={<Phone className="size-4" />}>
                  Call
                </Button>
              </a>
              <a
                href={whatsappLink(wa, `Namaste ${b.name}, maine aapko Apna Bhopal par dekha.`)}
                target="_blank"
                rel="noopener noreferrer"
              >
                <Button block variant="success" icon={<MessageCircle className="size-4" />}>
                  WhatsApp
                </Button>
              </a>
            </div>
            <dl className="mt-5 space-y-4 text-sm">
              <div className="flex gap-3">
                <Phone className="mt-0.5 size-4 shrink-0 text-slate-400" />
                <div>
                  <dt className="font-semibold text-slate-900">Phone</dt>
                  <dd className="text-slate-600">+91 {b.phone}</dd>
                </div>
              </div>
              {b.address && (
                <div className="flex gap-3">
                  <MapPin className="mt-0.5 size-4 shrink-0 text-slate-400" />
                  <div>
                    <dt className="font-semibold text-slate-900">Address</dt>
                    <dd className="text-slate-600">
                      {b.address}, {b.area}
                    </dd>
                  </div>
                </div>
              )}
              {b.timing && (
                <div className="flex gap-3">
                  <Clock className="mt-0.5 size-4 shrink-0 text-slate-400" />
                  <div>
                    <dt className="font-semibold text-slate-900">Timing</dt>
                    <dd className="text-slate-600">{b.timing}</dd>
                  </div>
                </div>
              )}
            </dl>
            <a href={mapsLink(b)} target="_blank" rel="noopener noreferrer" className="mt-5 block">
              <Button block variant="outline" icon={<Navigation className="size-4" />}>
                Directions (Google Maps)
              </Button>
            </a>
          </Card>
        </aside>
      </div>

      <ReviewsSection slug={b.slug} />
    </div>
  );
}
