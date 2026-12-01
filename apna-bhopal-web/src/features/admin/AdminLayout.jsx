import { NavLink, Outlet, useNavigate } from "react-router-dom";
import { ClipboardCheck, Globe, Image, LayoutGrid, LogOut, Mail, Users } from "lucide-react";
import { Logo } from "@/components/layout/Logo";
import { useAuth } from "@/features/auth/authStore";
import { useAdminBusinesses, useMessages } from "./adminApi";
import { cn } from "@/lib/cn";

const NAV = [
  { to: "moderation", label: "Business Moderation", Icon: ClipboardCheck },
  { to: "categories", label: "Categories", Icon: LayoutGrid },
  { to: "banners", label: "Banners", Icon: Image },
  { to: "admins", label: "Admins", Icon: Users },
  { to: "messages", label: "Messages", Icon: Mail },
];

export function AdminLayout() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  const pending = useAdminBusinesses("PENDING");
  const messages = useMessages();
  const counts = { moderation: pending.data?.length, messages: messages.data?.length };
  const doLogout = () => {
    logout();
    navigate("/login?role=ADMIN");
  };
  return (
    <div className="min-h-dvh bg-slate-50 lg:grid lg:grid-cols-[256px_1fr]">
      <aside className="border-b border-slate-200 bg-white lg:sticky lg:top-0 lg:flex lg:h-dvh lg:flex-col lg:border-b-0 lg:border-r">
        <div className="flex items-center justify-between px-4 py-4 lg:px-5">
          <Logo />
          <span className="rounded-md bg-brand-50 px-2 py-0.5 text-xs font-bold text-brand-700">ADMIN</span>
        </div>
        <nav className="flex gap-1 overflow-x-auto px-3 pb-3 lg:flex-1 lg:flex-col lg:overflow-visible lg:pb-0">
          {NAV.map(({ to, label, Icon }) => (
            <NavLink
              key={to}
              to={to}
              className={({ isActive }) =>
                cn(
                  "flex shrink-0 items-center gap-3 rounded-lg px-3 py-2.5 text-sm font-semibold transition-colors",
                  isActive ? "bg-brand-600 text-white" : "text-slate-600 hover:bg-slate-100",
                )
              }
            >
              <Icon className="size-4" />
              <span className="whitespace-nowrap">{label}</span>
              {!!counts[to] && (
                <span className="ml-auto rounded-full bg-accent-500 px-2 text-xs font-bold text-white">
                  {counts[to]}
                </span>
              )}
            </NavLink>
          ))}
        </nav>
        <div className="hidden border-t border-slate-100 p-4 lg:block">
          <p className="truncate text-xs text-slate-500">{user?.email || user?.mobile}</p>
          <div className="mt-2 flex gap-2">
            <button
              onClick={() => navigate("/")}
              className="flex items-center gap-1.5 rounded-lg px-2 py-1.5 text-xs font-semibold text-slate-600 hover:bg-slate-100"
            >
              <Globe className="size-3.5" /> Website
            </button>
            <button
              onClick={doLogout}
              className="flex items-center gap-1.5 rounded-lg px-2 py-1.5 text-xs font-semibold text-red-600 hover:bg-red-50"
            >
              <LogOut className="size-3.5" /> Logout
            </button>
          </div>
        </div>
      </aside>
      <main className="min-w-0 p-4 sm:p-6 lg:p-8">
        <div className="mb-4 flex justify-end gap-2 lg:hidden">
          <button onClick={() => navigate("/")} className="rounded-lg px-2 py-1 text-xs font-semibold text-slate-600">
            Website
          </button>
          <button onClick={doLogout} className="rounded-lg px-2 py-1 text-xs font-semibold text-red-600">
            Logout
          </button>
        </div>
        <Outlet />
      </main>
    </div>
  );
}
