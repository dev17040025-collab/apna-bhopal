export const EMAIL_RE = /^[^\s@]+@[^\s@]+\.[^\s@]{2,}$/;

export const MOBILE_RE = /^[6-9]\d{9}$/;

export function formatDate(iso) {
  if (!iso) return "";
  const d = new Date(iso);
  if (Number.isNaN(d.getTime())) return iso;
  return d.toLocaleDateString("en-IN", { day: "numeric", month: "short", year: "numeric" });
}

export function categoryLabel(b) {
  return b.category ?? b.customCategory ?? "Other";
}

export function coverPhoto(b) {
  return b.photos.length > 0 ? b.photos[0].url : null;
}

export function whatsappLink(num, text) {
  const q = text ? `?text=${encodeURIComponent(text)}` : "";
  return `https://wa.me/91${num}${q}`;
}

export function mapsLink(b) {
  const q = [b.name, b.address, b.area, b.city].filter(Boolean).join(", ");
  return `https://www.google.com/maps/search/?api=1&query=${encodeURIComponent(q)}`;
}

/** Login id for OTP: email (lower-cased) or 10-digit mobile. */
export function loginIdBody(id) {
  const v = id.trim();
  return EMAIL_RE.test(v) ? { email: v.toLowerCase() } : { mobile: v };
}
