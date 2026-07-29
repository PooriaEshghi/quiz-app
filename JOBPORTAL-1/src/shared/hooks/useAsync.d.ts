import type { Dispatch, SetStateAction } from "react";

export function useAsync<T = unknown>(initialData?: T): {
  data: T;
  error: string | null;
  loading: boolean;
  execute: <R = T>(fn: () => Promise<R>) => Promise<R>;
  setData: Dispatch<SetStateAction<T>>;
  setError: Dispatch<SetStateAction<string | null>>;
  reset: () => void;
};
