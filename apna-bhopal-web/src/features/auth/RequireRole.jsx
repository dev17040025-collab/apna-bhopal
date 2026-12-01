import { Navigate, Outlet, useLocation, useNavigate } from "react-router-dom";
import { ShieldAlert } from "lucide-react";
import { useAuth } from "./authStore";
import { Button } from "@/components/ui/Button";

const ROLE_NAME = { CLIENT: "Customer", OWNER: "Owner", ADMIN: "Admin" };

/**
 * Route guard. Not logged in -> login page for the needed role.
 * Logged in with another role -> explain and offer to switch account.
 */
export function RequireRole({ roles, children }) {
  const { user, isLoggedIn, logout } = useAuth();
  const location = useLocation();
  const navigate = useNavigate();
  const next = encodeURIComponent(location.pathname + location.search);
  if (!isLoggedIn || !user) {
    return <Navigate to={`/login?role=${roles[0]}&next=${next}`} replace />;
  }
  if (!roles.includes(user.role)) {
    const need = roles[0];
    return (
      <div className="container-page flex justify-center py-16">
        <div className="max-w-md rounded-2xl border border-slate-200 bg-white p-8 text-center shadow-sm">
          <ShieldAlert className="mx-auto mb-3 size-10 text-amber-500" />
          <h1 className="text-xl font-bold">{ROLE_NAME[need]} login chahiye</h1>
          <p className="mt-2 text-sm text-slate-600">
            Aap abhi <b>{ROLE_NAME[user.role]}</b> ke roop mein login hain. Ye page sirf {ROLE_NAME[need]} ke liye hai.
          </p>
          <Button
            className="mt-5"
            onClick={() => {
              logout();
              navigate(`/login?role=${need}&next=${next}`);
            }}
          >
            {ROLE_NAME[need]} ke roop mein login karein
          </Button>
        </div>
      </div>
    );
  }
  return children ? <>{children}</> : <Outlet />;
}
