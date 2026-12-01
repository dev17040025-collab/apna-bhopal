import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { api } from "@/lib/api";

const BASE = "/api/owner/businesses";

export const ownerApi = {
  mine: () => api.get(BASE).then((r) => r.data),
  one: (id) => api.get(`${BASE}/${id}`).then((r) => r.data),
  create: (body) => api.post(BASE, body).then((r) => r.data),
  update: (id, body) => api.put(`${BASE}/${id}`, body).then((r) => r.data),
  remove: (id) => api.delete(`${BASE}/${id}`).then(() => undefined),
  addPhoto: (id, file, name = "photo.jpg") => {
    const fd = new FormData();
    fd.append("file", file, name);
    // Let the browser set the multipart boundary.
    return api.post(`${BASE}/${id}/photos`, fd, { headers: { "Content-Type": undefined } }).then((r) => r.data);
  },
  deletePhoto: (id, photoId) => api.delete(`${BASE}/${id}/photos/${photoId}`).then((r) => r.data),
};

export const useMyBusinesses = () => useQuery({ queryKey: ["owner", "businesses"], queryFn: ownerApi.mine });

export const useMyBusiness = (id) =>
  useQuery({ queryKey: ["owner", "business", id], queryFn: () => ownerApi.one(id), enabled: !!id });

/** All owner writes refresh the owner lists and the public pages. */
function useOwnerMutation(fn) {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: fn,
    onSuccess: (data) => {
      qc.invalidateQueries({ queryKey: ["owner"] });
      qc.invalidateQueries({ queryKey: ["home"] });
      qc.invalidateQueries({ queryKey: ["businesses"] });
      const b = data;
      if (b && typeof b === "object" && "id" in b) qc.setQueryData(["owner", "business", b.id], b);
    },
  });
}

export const useCreateBusiness = () => useOwnerMutation((body) => ownerApi.create(body));

export const useUpdateBusiness = () => useOwnerMutation(({ id, body }) => ownerApi.update(id, body));

export const useDeleteBusiness = () => useOwnerMutation((id) => ownerApi.remove(id));

export const useAddPhoto = () => useOwnerMutation(({ id, file }) => ownerApi.addPhoto(id, file));

export const useDeletePhoto = () => useOwnerMutation(({ id, photoId }) => ownerApi.deletePhoto(id, photoId));
