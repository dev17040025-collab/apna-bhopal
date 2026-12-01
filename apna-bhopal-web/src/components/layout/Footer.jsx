import { Link } from "react-router-dom";
import { Mail, Phone } from "lucide-react";
import { Logo } from "./Logo";
import { SITE } from "@/lib/config";

export function Footer() {
  return (
    <footer className="mt-16 bg-brand-900 text-brand-100">
      <div className="container-page grid gap-8 py-10 sm:grid-cols-3">
        <div>
          <Logo light />
          <p className="mt-3 max-w-xs text-sm text-brand-200">
            Bhopal ke local shops, services aur professionals: sab ek jagah, verified aur bharosemand.
          </p>
        </div>
        <div>
          <h3 className="mb-3 text-sm font-bold uppercase tracking-wide text-white">Explore</h3>
          <ul className="space-y-2 text-sm">
            <li>
              <Link className="hover:text-white" to="/businesses">
                All Businesses
              </Link>
            </li>
            <li>
              <Link className="hover:text-white" to="/categories">
                Categories
              </Link>
            </li>
            <li>
              <Link className="hover:text-white" to="/owner/new">
                Apni business jodein
              </Link>
            </li>
            <li>
              <Link className="hover:text-white" to="/about">
                About Us
              </Link>
            </li>
          </ul>
        </div>
        <div>
          <h3 className="mb-3 text-sm font-bold uppercase tracking-wide text-white">Contact</h3>
          <ul className="space-y-2 text-sm">
            <li className="flex items-center gap-2">
              <Phone className="size-4" /> {SITE.phone}
            </li>
            <li className="flex items-center gap-2">
              <Mail className="size-4" />{" "}
              <a className="hover:text-white" href={`mailto:${SITE.email}`}>
                {SITE.email}
              </a>
            </li>
          </ul>
        </div>
      </div>
      <div className="border-t border-brand-800 py-4 text-center text-xs text-brand-300">
        © {new Date().getFullYear()} {SITE.name}. All rights reserved.
      </div>
    </footer>
  );
}
