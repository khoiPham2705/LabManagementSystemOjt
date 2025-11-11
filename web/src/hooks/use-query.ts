import { useState, useEffect } from "react";

export function useQuery(delay: number = 300) {
  const [query, setQuery] = useState("");
  const [debouncedQuery, setDebouncedQuery] = useState(query);

  useEffect(() => {
    const handler = setTimeout(() => {
      setDebouncedQuery(query);
    }, Math.max(0, delay));

    return () => clearTimeout(handler);
  }, [query, delay]);

  const delaying = query !== debouncedQuery;

  return { query, debouncedQuery, setQuery, delaying };
}
