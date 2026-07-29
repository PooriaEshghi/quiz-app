import { wrapPromise } from "./wrapPromise";

/**
 * Cache di resource Suspense, chiavi stringa.
 *
 * Uso:
 *   const cache = createResourceCache();
 *   const resource = cache.get("quizzes", () => fetchAllQuizzes());
 *   const data = resource.read(); // in un componente sotto <Suspense>
 *   cache.invalidate("quizzes");  // forza nuovo fetch al prossimo get/read
 */
export function createResourceCache() {
  /** @type {Map<string, ReturnType<typeof wrapPromise>>} */
  const map = new Map();

  return {
    /**
     * @template T
     * @param {string} key
     * @param {() => Promise<T>} fetcher
     */
    get(key, fetcher) {
      if (!map.has(key)) {
        map.set(key, wrapPromise(fetcher()));
      }
      return map.get(key);
    },

    /** Invalida una chiave (o tutte se key omessa). */
    invalidate(key) {
      if (key === undefined) {
        map.clear();
        return;
      }
      map.delete(key);
    },

    has(key) {
      return map.has(key);
    },

    clear() {
      map.clear();
    },
  };
}
