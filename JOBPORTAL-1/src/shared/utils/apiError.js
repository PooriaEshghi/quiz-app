export function getApiErrorMessage(error) {
  const d = error?.response?.data;
  if (typeof d === "string") return d;
  if (d?.message) return d.message;
  if (d?.error) return d.error;
  return error?.message || "Errore di rete";
}