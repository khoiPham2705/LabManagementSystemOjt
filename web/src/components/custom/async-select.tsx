import { useEffect, useState } from "react";

import { Select, type T_Option, type T_SelectOptions } from "@components/shared/selects";

type T_AsyncSelectProps<T> = Omit<T_SelectOptions, "options"> & {
  fetcher: () => Promise<T[]>;
  mapItem: (item: T) => T_Option;
};

export function AsyncSelect<T>(props: T_AsyncSelectProps<T>) {
  const { fetcher, mapItem, ...selectProps } = props;

  const [options, setOptions] = useState<T_Option[]>([]);
  const [loading, setLoading] = useState(true);
  const [err, setErr] = useState<string | null>(null);

  useEffect(() => {
    let active = true;

    setLoading(true);

    fetcher()
      .then((data) => {
        if (!active) return;
        setOptions(data.map(mapItem));
        setErr(null);
      })
      .catch((e) => {
        if (!active) return;
        setErr(e?.message ?? "Failed to load");
      })
      .finally(() => {
        if (active) setLoading(false);
      });

    return () => {
      active = false;
    };
  }, []);

  if (loading) {
    return (
      <Select
        {...selectProps}
        options={[{ name: "Loading...", value: "" }]}
        disableSearch
        className="pointer-events-none animate-pulse"
      />
    );
  }

  if (err) {
    return (
      <Select
        {...selectProps}
        options={[{ name: `Error: ${err}`, value: "" }]}
        disableSearch
        className="pointer-events-none"
      />
    );
  }

  return <Select {...selectProps} options={options} />;
}
