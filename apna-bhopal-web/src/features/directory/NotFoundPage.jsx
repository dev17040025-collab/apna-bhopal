import { Link } from "react-router-dom";
import { Button } from "@/components/ui/Button";

export function NotFoundPage() {
  return (
    <div className="container-page flex flex-col items-center py-24 text-center">
      <p className="text-6xl font-extrabold text-brand-200">404</p>
      <h1 className="mt-2 text-2xl font-bold">Ye page nahi mila</h1>
      <p className="mt-1 text-slate-500">Link galat ho sakta hai.</p>
      <Link to="/" className="mt-6">
        <Button>Home par jayein</Button>
      </Link>
    </div>
  );
}
