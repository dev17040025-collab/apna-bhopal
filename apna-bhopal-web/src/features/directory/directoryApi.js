import { keepPreviousData, useMutation, useQuery } from "@tanstack/react-query";
import { api } from "@/lib/api";
import { CITY, PAGE_SIZE } from "@/lib/config";

export const directoryApi = {
  home: () => api.get(`/api/public/${CITY.slug}/home`).then((r) => r.data),
  categories: () => api.get("/api/categories").then((r) => r.data),
  areas: () => api.get(`/api/cities/${CITY.slug}/areas`).then((r) => r.data),
  banners: (placement) => api.get("/api/public/banners", { params: { placement } }).then((r) => r.data),
  search: (p) =>
    api
      .get(`/api/public/${CITY.slug}/businesses`, {
        params: {
          category: p.category || undefined,
          areaId: p.areaId || undefined,
          q: p.q || undefined,
          page: p.page ?? 0,
          size: p.size ?? PAGE_SIZE,
        },
      })
      .then((r) => r.data),
  detail: (slug) => api.get(`/api/public/${CITY.slug}/businesses/${slug}`).then((r) => r.data),
  contact: (body) => api.post("/api/public/contact", body).then((r) => r.data),
};

export const useHome = () => useQuery({ queryKey: ["home"], queryFn: directoryApi.home });

export const useCategories = () =>
  useQuery({ queryKey: ["categories"], queryFn: directoryApi.categories, staleTime: 10 * 60_000 });

export const useAreas = () => useQuery({ queryKey: ["areas"], queryFn: directoryApi.areas, staleTime: 10 * 60_000 });

export const useSearch = (p) =>
  useQuery({ queryKey: ["businesses", p], queryFn: () => directoryApi.search(p), placeholderData: keepPreviousData });

export const useBusiness = (slug) =>
  useQuery({ queryKey: ["business", slug], queryFn: () => directoryApi.detail(slug), enabled: !!slug });

export const useContact = () => useMutation({ mutationFn: directoryApi.contact });
