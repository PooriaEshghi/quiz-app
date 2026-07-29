/**
 * Adatta una Promise al protocollo Suspense di React.
 *
 * - pending  → throw promise  (Suspense mostra fallback)
 * - error    → throw error    (Error Boundary mostra fallback errore)
 * - success  → return data
 *
 * @template T
 * @param {Promise<T>} promise
 * @returns {{ read: () => T }}
 */
export function wrapPromise(promise) {
  let status = "pending";
  /** @type {T | any} */
  let result;

  const suspender = Promise.resolve(promise).then(
    (data) => {
      status = "success";
      result = data;
    },
    (error) => {
      status = "error";
      result = error;
    }
  );

  return {
    read() {
      if (status === "pending") {
        // React sospende il componente fino a resolve/reject
        throw suspender;
      }
      if (status === "error") {
        throw result;
      }
      return result;
    },
  };
}
