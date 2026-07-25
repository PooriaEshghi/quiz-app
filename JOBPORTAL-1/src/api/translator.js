/**
 * Translator per le risposte Axios.
 *
 * Axios restituisce un envelope:
 *   { data, status, statusText, headers, config, request }
 *
 * Noi vogliamo solo il payload utile (`data` → Object | Array | primitive).
 */

/**
 * Estrae solo il body dalla risposta Axios completa.
 * @param {import('axios').AxiosResponse} response
 * @returns {*} payload del backend
 */
export const translateResponse = (response) => {
  if (response == null) return response;
  // Già unwrapped (es. se un interceptor ha già restituito .data)
  if (typeof response === "object" && "data" in response && "status" in response) {
    return response.data;
  }
  return response;
};

/**
 * Awaits una Promise Axios e restituisce solo `data`.
 * @template T
 * @param {Promise<import('axios').AxiosResponse<T>>} axiosPromise
 * @returns {Promise<T>}
 */
export const withData = async (axiosPromise) => {
  const response = await axiosPromise;
  return translateResponse(response);
};
