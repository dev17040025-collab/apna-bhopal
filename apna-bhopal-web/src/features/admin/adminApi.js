import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { api } from "@/lib/api";

export const adminApi = {
  businesses: (status) => api.get("/api/admin/businesses", { params: { status } }).then((r) => r.data),
  approve: (id) => api.put(`/api/admin/businesses/${id}/approve`).then((r) => r.data),
  reject: (id, reason) => api.put(`/api/admin/businesses/${id}/reject`, { reason }).then((r) => r.data),
  featured: (id, body) => api.put(`/api/admin/businesses/${id}/featured`, body).then((r) => r.data),
  verified: (id, verified) => api.put(`/api/admin/businesses/${id}/verified`, { verified }).then((r) => r.data),
  deleteBusiness: (id) => api.delete(`/api/admin/businesses/${id}`).then(() => undefined),
  categories: () => api.get("/api/admin/categories").then((r) => r.data),
  createCategory: (body) => api.post("/api/admin/categories", body).then((r) => r.data),
  updateCategory: (id, body) => api.put(`/api/admin/categories/${id}`, body).then((r) => r.data),
  banners: () => api.get("/api/admin/banners").then((r) => r.data),
  createBanner: (body) => api.post("/api/admin/banners", body).then((r) => r.data),
  updateBanner: (id, body) => api.put(`/api/admin/banners/${id}`, body).then((r) => r.data),
  deleteBanner: (id) => api.delete(`/api/admin/banners/${id}`).then(() => undefined),
  admins: () => api.get("/api/admin/admins").then((r) => r.data),
  addAdmin: (body) => api.post("/api/admin/admins", body).then((r) => r.data),
  removeAdmin: (id) => api.delete(`/api/admin/admins/${id}`).then(() => undefined),
  messages: () => api.get("/api/admin/messages").then((r) => r.data),
  deleteMessage: (id) => api.delete(`/api/admin/messages/${id}`).then(() => undefined),
};

/** Mutation that refreshes the given query groups on success. */
export function useAdminMutation(fn, invalidate) {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: fn,
    onSuccess: () => invalidate.forEach((k) => qc.invalidateQueries({ queryKey: k })),
  });
}

export const useAdminBusinesses = (status) =>
  useQuery({ queryKey: ["admin", "businesses", status], queryFn: () => adminApi.businesses(status), staleTime: 0 });

export const useAdminCategories = () => useQuery({ queryKey: ["admin", "categories"], queryFn: adminApi.categories });

export const useAdminBanners = () => useQuery({ queryKey: ["admin", "banners"], queryFn: adminApi.banners });

export const useAdmins = () => useQuery({ queryKey: ["admin", "admins"], queryFn: adminApi.admins });

export const useMessages = () =>
  useQuery({ queryKey: ["admin", "messages"], queryFn: adminApi.messages, staleTime: 0 });
// Public data that admin changes affect
export const PUBLIC_KEYS = [["home"], ["businesses"], ["business"], ["categories"]];
