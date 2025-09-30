import { useCallback, useRef, useState } from "react";

export default function useSelectedIndexes(initialIndexes: number[] = []) {
  const lastIndex = useRef(-1);
  const [selectedIndexes, setSelectedIndexes] = useState<number[]>(initialIndexes);

  const add = useCallback((index: number) => {
    setSelectedIndexes((prev) => (prev.includes(index) ? prev : [...prev, index]));
    lastIndex.current = index;
  }, []);

  const remove = useCallback((index: number) => {
    setSelectedIndexes((prev) => prev.filter((i) => i !== index));
    lastIndex.current = index;
  }, []);

  const set = useCallback((i: number) => {
    setSelectedIndexes([i]);
    lastIndex.current = i;
  }, []);

  const isActive = useCallback(
    (index: number): boolean => {
      return selectedIndexes.includes(index);
    },
    [selectedIndexes]
  );

  const selectRange = useCallback((a: number, b: number) => {
    lastIndex.current = a;

    if (a === b) return;

    const [start, end] = a < b ? [a, b] : [b, a];

    // console.log(start, end);

    setSelectedIndexes((_p) => {
      const set = new Set<number>(_p);

      for (let i = start; i <= end; i++) {
        set.add(i);
      }

      return Array.from(set);
    });
  }, []);

  const toggle = useCallback((index: number) => {
    setSelectedIndexes((prev) =>
      prev.includes(index) ? prev.filter((i) => i !== index) : [...prev, index]
    );
  }, []);

  const clear = useCallback(() => {
    setSelectedIndexes([]);
  }, []);

  const value = {
    list: selectedIndexes,
    add,
    set,
    remove,
    isActive,
    toggle,
    clear,
    selectRange,
    lastIndex: lastIndex.current,
  };

  return value;
}
