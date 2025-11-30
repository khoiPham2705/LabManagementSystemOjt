import { useEffect, useState } from "react";

import { Select, type T_Option, type T_SelectOptions } from "@components/shared/selects";

type T_AsyncSelectProps<T> = Omit<T_SelectOptions, "options"> & {
  fetcher: () => Promise<T[]>;
  mapItem: (item: T) => T_Option;
  onSelect?: (item: T) => void;
  onDataLoad?: (data: T[] | string) => void;
};

export function AsyncSelect<T>(props: T_AsyncSelectProps<T>) {
  const { fetcher, mapItem, ...selectProps } = props;

  const [data, setData] = useState<T[] | string>("Loading");
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    if (!props.onDataLoad) return;
    props.onDataLoad(data);
  }, [data]);

  useEffect(() => {
    let active = true;

    setLoading(true);

    fetcher()
      .then((data) => {
        if (!active) return;
        setData(data);
      })
      .catch((e) => {
        if (!active) return;
        setData(e?.message ?? "Failed to load");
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
        disableSearch
        className={`pointer-events-none animate-pulse ${selectProps.className}`}
      />
    );
  }

  if (typeof data === "string") {
    return (
      <Select
        {...selectProps}
        options={[{ sub: `Error: ${data}`, value: "" }]}
        disableSearch
        className="pointer-events-none"
      />
    );
  }

  return (
    <Select
      {...selectProps}
      options={data.map(mapItem)}
      onValue={(v) => {
        if (props.onValue) props.onValue(v);
      }}
    />
  );
}
