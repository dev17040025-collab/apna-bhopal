import { useEffect } from "react";
import { Navigate, Route, Routes, useLocation, useNavigate } from "react-router-dom";
import { PublicLayout } from "@/components/layout/PublicLayout";
import { RequireRole } from "@/features/auth/RequireRole";
import { LoginPage } from "@/features/auth/LoginPage";
import { HomePage } from "@/features/directory/HomePage";
import { BusinessesPage } from "@/features/directory/BusinessesPage";
import { BusinessDetailPage } from "@/features/directory/BusinessDetailPage";
import { CategoriesPage } from "@/features/directory/CategoriesPage";
import { ContactPage } from "@/features/directory/ContactPage";
import { AboutPage } from "@/features/directory/AboutPage";
import { NotFoundPage } from "@/features/directory/NotFoundPage";
import { MyReviewsPage } from "@/features/reviews/MyReviewsPage";
import { OwnerDashboard } from "@/features/owner/OwnerDashboard";
import { BusinessFormPage } from "@/features/owner/BusinessFormPage";
import { AdminLayout } from "@/features/admin/AdminLayout";
import { ModerationTab } from "@/features/admin/ModerationTab";
import { CategoriesTab } from "@/features/admin/CategoriesTab";
import { BannersTab } from "@/features/admin/BannersTab";
import { AdminsTab } from "@/features/admin/AdminsTab";
import { MessagesTab } from "@/features/admin/MessagesTab";
import { toast } from "@/components/ui/toast";

/** When the API says 401 (token expired), send the user to login and come back after. */
function useSessionExpiry() {
  const navigate = useNavigate();
  const location = useLocation();
  useEffect(() => {
    const onExpired = () => {
      toast.info("Session khatam ho gaya, dobara login karein");
      navigate(`/login?next=${encodeURIComponent(location.pathname + location.search)}`);
    };
    window.addEventListener("auth:expired", onExpired);
    return () => window.removeEventListener("auth:expired", onExpired);
  }, [navigate, location]);
}

function ScrollToTop() {
  const { pathname } = useLocation();
  useEffect(() => {
    window.scrollTo(0, 0);
  }, [pathname]);
  return null;
}

export default function App() {
  useSessionExpiry();
  return (
    <>
      <ScrollToTop />
      <Routes>
        <Route element={<PublicLayout />}>
          <Route index element={<HomePage />} />
          <Route path="businesses" element={<BusinessesPage />} />
          <Route path="b/:slug" element={<BusinessDetailPage />} />
          <Route path="categories" element={<CategoriesPage />} />
          <Route path="contact" element={<ContactPage />} />
          <Route path="about" element={<AboutPage />} />
          <Route path="login" element={<LoginPage />} />

          <Route
            path="my-reviews"
            element={
              <RequireRole roles={["CLIENT", "OWNER", "ADMIN"]}>
                <MyReviewsPage />
              </RequireRole>
            }
          />

          <Route path="owner" element={<RequireRole roles={["OWNER"]} />}>
            <Route index element={<OwnerDashboard />} />
            <Route path="new" element={<BusinessFormPage />} />
            <Route path="edit/:id" element={<BusinessFormPage />} />
          </Route>

          <Route path="*" element={<NotFoundPage />} />
        </Route>

        <Route
          path="admin"
          element={
            <RequireRole roles={["ADMIN"]}>
              <AdminLayout />
            </RequireRole>
          }
        >
          <Route index element={<Navigate to="moderation" replace />} />
          <Route path="moderation" element={<ModerationTab />} />
          <Route path="categories" element={<CategoriesTab />} />
          <Route path="banners" element={<BannersTab />} />
          <Route path="admins" element={<AdminsTab />} />
          <Route path="messages" element={<MessagesTab />} />
        </Route>
      </Routes>
    </>
  );
}
