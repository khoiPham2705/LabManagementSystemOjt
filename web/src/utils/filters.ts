function filterFlexible(item: unknown, query: string): boolean {
  const q = query.toLowerCase();

  if (typeof item === "string") {
    return item.toLowerCase().includes(q);
  }

  if (Array.isArray(item)) {
    return item.some((v) => filterFlexible(v, query));
  }

  if (item && typeof item === "object") {
    return Object.values(item).some((v) => filterFlexible(v, query));
  }

  return false;
}

export function filterByueryAuto<T extends Record<string, any>>(
  items: T[],
  query: string
): T[] {
  const q = query.toLowerCase();

  return items.filter((item) =>
    Object.values(item)
      .filter((value) => typeof value === "string")
      .some((value) => value.toLowerCase().includes(q))
  );
}

export function filterByQueryDeep<T>(items: T[], query: string): T[] {
  return items.filter((item) => filterFlexible(item, query));
}
