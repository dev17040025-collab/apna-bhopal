/** Resize a photo in the browser (max 1400px, JPEG) so uploads stay under the 3 MB backend limit. */
export function shrinkImage(file, max = 1400, quality = 0.85) {
  return new Promise((resolve, reject) => {
    if (!/^image\/(jpeg|png|webp)$/.test(file.type)) {
      reject(new Error("Sirf JPG, PNG ya WEBP photo chunein"));
      return;
    }
    const url = URL.createObjectURL(file);
    const img = new Image();
    img.onerror = () => {
      URL.revokeObjectURL(url);
      reject(new Error("Ye photo khul nahi rahi"));
    };
    img.onload = () => {
      URL.revokeObjectURL(url);
      const k = Math.min(1, max / Math.max(img.width, img.height));
      const canvas = document.createElement("canvas");
      canvas.width = Math.round(img.width * k);
      canvas.height = Math.round(img.height * k);
      const ctx = canvas.getContext("2d");
      if (!ctx) {
        reject(new Error("Photo process nahi ho payi"));
        return;
      }
      ctx.drawImage(img, 0, 0, canvas.width, canvas.height);
      canvas.toBlob((b) => (b ? resolve(b) : reject(new Error("Photo chhoti nahi ho payi"))), "image/jpeg", quality);
    };
    img.src = url;
  });
}
