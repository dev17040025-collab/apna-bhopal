import { useEffect, useRef, useState } from "react";
import { Link, NavLink, useLocation, useNavigate } from "react-router-dom";
import {
  ChevronDown,
  LayoutDashboard,
  LogOut,
  Menu,
  MessageSquareText,
  Plus,
  ShieldCheck,
  User,
  X,
} from "lucide-react";
import { Logo } from "./Logo";
import { Button } from "@/components/ui/Button";
import { useAuth } from "@/features/auth/authStore";
import { cn } from "@/lib/cn";
import { toast } from "@/components/ui/toast";

const LINKS = [
  { to: "/", label: "Home", end: true },
  { to: "/categories", label: "Categories" },
  { to: "/businesses", label: "All Businesses" },
  { to: "/about", label: "About Us" },
  { to: "/contact", label: "Contact" },
];

export function Navbar() {
  const { user, isLoggedIn, logout } = useAuth();
  const [open, setOpen] = useState(false);
  const [menu, setMenu] = useState(false);
  const menuRef = useRef(null);
  const navigate = useNavigate();
  const { pathname } = useLocation();
  useEffect(() => {
    setOpen(false);
    setMenu(false);
  }, [pathname]);
  useEffect(() => {
    const close = (e) => {
      if (menuRef.current && !menuRef.current.contains(e.target)) setMenu(false);
    };
    document.addEventListener("mousedown", close);
    return () => document.removeEventListener("mousedown", close);
  }, []);
  const doLogout = () => {
    logout();
    toast.success("Logout ho gaye");
    navigate("/");
  };
  const displayName = user?.name || user?.email || user?.mobile || "Account";
  const accountLinks = (
    <>
      {user?.role === "OWNER" && (
        <Link to="/owner" className="flex items-center gap-2 rounded-lg px-3 py-2 text-sm hover:bg-slate-100">
          <LayoutDashboard className="size-4" /> Meri Businesses
        </Link>
      )}
      {user?.role === "ADMIN" && (
        <Link to="/admin" className="flex items-center gap-2 rounded-lg px-3 py-2 text-sm hover:bg-slate-100">
          <ShieldCheck className="size-4" /> Admin Panel
        </Link>
      )}
      <Link to="/my-reviews" className="flex items-center gap-2 rounded-lg px-3 py-2 text-sm hover:bg-slate-100">
        <MessageSquareText className="size-4" /> Mere Reviews
      </Link>
      <button
        onClick={doLogout}
        className="flex w-full items-center gap-2 rounded-lg px-3 py-2 text-left text-sm text-red-600 hover:bg-red-50"
      >
        <LogOut className="size-4" /> Logout
      </button>
    </>
  );
  return (
    <header className="sticky top-0 z-40 border-b border-slate-200/80 bg-white/90 backdrop-blur">
      <div className="container-page flex h-16 items-center justify-between gap-4">
        <Logo />

        <nav className="hidden items-center gap-1 lg:flex">
          {LINKS.map((l) => (
            <NavLink
              key={l.to}
              to={l.to}
              end={l.end}
              className={({ isActive }) =>
                cn(
                  "rounded-lg px-3 py-2 text-sm font-semibold transition-colors",
                  isActive ? "text-brand-700 bg-brand-50" : "text-slate-600 hover:text-brand-700",
                )
              }
            >
              {l.label}
            </NavLink>
          ))}
        </nav>

        <div className="flex items-center gap-2">
          {isLoggedIn ? (
            <div className="relative hidden sm:block" ref={menuRef}>
              <button
                onClick={() => setMenu((m) => !m)}
                className="flex max-w-48 items-center gap-2 rounded-full border border-slate-200 py-1 pl-1 pr-3 text-sm font-semibold text-slate-700 hover:bg-slate-50"
              >
                <span className="flex size-7 items-center justify-center rounded-full bg-brand-100 text-brand-700">
                  <User className="size-4" />
                </span>
                <span className="truncate">{displayName}</span>
                <ChevronDown className="size-4 shrink-0" />
              </button>
              {menu && (
                <div className="absolute right-0 mt-2 w-56 rounded-xl border border-slate-200 bg-white p-1.5 shadow-lg">
                  {accountLinks}
                </div>
              )}
            </div>
          ) : (
            <Link
              to="/login"
              className="hidden rounded-lg px-3 py-2 text-sm font-semibold text-brand-700 hover:bg-brand-50 sm:block"
            >
              Login
            </Link>
          )}
          <Button
            variant="accent"
            size="sm"
            className="hidden sm:inline-flex"
            icon={<Plus className="size-4" />}
            onClick={() => navigate("/owner/new")}
          >
            Add Your Business
          </Button>
          <button
            className="rounded-lg p-2 text-slate-700 hover:bg-slate-100 lg:hidden"
            onClick={() => setOpen((o) => !o)}
            aria-label="Menu"
          >
            {open ? <X className="size-6" /> : <Menu className="size-6" />}
          </button>
        </div>
      </div>

      {open && (
        <div className="border-t border-slate-200 bg-white lg:hidden">
          <div className="container-page space-y-1 py-3">
            {LINKS.map((l) => (
              <NavLink
                key={l.to}
                to={l.to}
                end={l.end}
                className={({ isActive }) =>
                  cn(
                    "block rounded-lg px-3 py-2 text-sm font-semibold",
                    isActive ? "bg-brand-50 text-brand-700" : "text-slate-700",
                  )
                }
              >
                {l.label}
              </NavLink>
            ))}
            <div className="my-2 border-t border-slate-100" />
            {isLoggedIn ? (
              <>
                <p className="px-3 pb-1 text-xs font-medium text-slate-500">Logged in: {displayName}</p>
                {accountLinks}
              </>
            ) : (
              <Link to="/login" className="block rounded-lg px-3 py-2 text-sm font-semibold text-brand-700">
                Login
              </Link>
            )}
            <Button
              variant="accent"
              block
              className="mt-2"
              icon={<Plus className="size-4" />}
              onClick={() => navigate("/owner/new")}
            >
              Add Your Business
            </Button>
          </div>
        </div>
      )}
    </header>
  );
}
