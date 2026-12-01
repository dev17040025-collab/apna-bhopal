import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { api } from "@/lib/api";
import { CITY } from "@/lib/config";
// All of these go to review-service (port 8082) through the Vite proxy.
export const reviewsApi = {
  summary: (slug) => api.get(`/api/public/${CITY.slug}/businesses/${slug}/reviews`).then((r) => r.data),
  mine: (slug) => api.get(`/api/user/${CITY.slug}/businesses/${slug}/reviews/mine`).then((r) => r.data),
  save: (slug, body) => api.post(`/api/user/${CITY.slug}/businesses/${slug}/reviews`, body).then((r) => r.data),
  myAll: () => api.get("/api/user/reviews").then((r) => r.data),
};

export const useReviewSummary = (slug) =>
  useQuery({ queryKey: ["reviews", slug], queryFn: () => reviewsApi.summary(slug), enabled: !!slug, retry: 0 });

export const useMyReview = (slug, enabled) =>
  useQuery({
    queryKey: ["reviews", slug, "mine"],
    queryFn: () => reviewsApi.mine(slug),
    enabled: enabled && !!slug,
    retry: 0,
  });

export const useMyReviews = () => useQuery({ queryKey: ["my-reviews"], queryFn: reviewsApi.myAll });

export function useSaveReview(slug) {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (body) => reviewsApi.save(slug, body),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ["reviews", slug] });
      qc.invalidateQueries({ queryKey: ["my-reviews"] });
    },
  });
}
