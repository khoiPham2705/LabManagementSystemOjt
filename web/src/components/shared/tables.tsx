import { createContext, useContext, useMemo, useRef } from "react";

import useSelectedIndexes from "@hooks/use-selectable-index";
import useKeyboardSignals from "@hooks/use-keyboard";

type T_ColumnProps<T> = {
  render(item: T, index: number): React.ReactNode;
  header: React.ReactNode;
  width?: string | number;
} & React.ComponentProps<"div">;

type T_RowProps<T> = Omit<
  React.ComponentProps<"div">,
  "onContextMenu" | "onDoubleClickCapture" | "onClick"
> &
  Partial<{
    onClick(event: T_ExpandEvents<React.MouseEvent, T>): void;
    onDoubleClick(event: T_ExpandEvents<React.MouseEvent, T>): void;
    onContextMenu(event: T_ExpandEvents<React.MouseEvent, T>): void;
  }>;

type T_TableCtx = {
  activeIndexes: ReturnType<typeof useSelectedIndexes>;
};

type T_ExpandEvents<T, E> = T & {
  activeIndexes: ReturnType<typeof useSelectedIndexes>;
  targeteditem: E;
};

type T_TableProps<T> = Omit<React.ComponentProps<"div">, "children"> & {
  columns: T_ColumnProps<T>[];
  renderArr: T[];

  headerClassName?: string;
  columnClassName?: string;
  footerClassName?: string;

  rowProps?: (item: T, index: number) => T_RowProps<T>;

  columnGap?: number;
};

const merge = (c: string, ...q: (string | undefined)[]) =>
  [c, ...q.filter((e) => !!e)].join(" ");

function getWidthAndMergeWithDefaults(
  width: string | number | undefined,
  def: Partial<{ className: string; style: React.CSSProperties }>
) {
  const merged = {
    className: def.className ?? "",
    style: { ...(def?.style ?? {}), width },
  };

  if (!width || typeof width === "number") {
    return merged;
  }

  width = width.trim();

  if (width.startsWith("w-")) {
    merged.className += " " + width;
  }

  if (width === "auto") {
    merged.className += " flex-1";
  }

  return merged;
}

function getListRadius(indexes: number[]) {
  const list: Record<number, string | undefined> = {};

  if (indexes.length === 0) {
    return list;
  }

  const arr = [...indexes.sort((a, b) => a - b), -1];
  let start = arr[0],
    end = arr[0];

  for (let i = 1; i < arr.length; i++) {
    if (arr[i] === arr[i - 1] + 1 && arr[i] !== -1) {
      end = arr[i];
      continue;
    }

    if (start === end) {
      list[start] = "rounded-field";
    } else {
      list[start] = "rounded-t-lg";
      list[end] = "rounded-b-lg";
    }

    start = end = arr[i];
  }

  return list;
}

/**
 * ? Table global className definition
 * * t:       Table
 *
 * * hr:      Header
 * * hrc:     Header column
 *
 * * r:       Row
 * * rc:      Row column
 * * rccw:    Row column's content wrapper
 */

const CLSS = {
  t: "scrollbar my-table select-none text-sm rounded-field overflow-hidden h-full flex coll outline-0",

  hr: "p-2 min-h-4 flex font-semibold border-b-0 border-base-content/10 sticky top-0 bg-base-100 z-1",
  hrc: "h-full border-r-1 border-base-content/10 m-auto",

  r: "flex hover:bg-base-content/20 p-2 rounded-group",
  rc: "min-w-0 whitespace-nowrap line-ellipsis overflow-hidden",
  rccw: "w-full h-full overflow-hidden text-ellipsis cursor-auto",

  fr: "p-4 tactr",
};

const TableContext = createContext<T_TableCtx | null>(null);

export function useTableData() {
  const data = useContext(TableContext);

  if (data === null) {
    throw new Error("useTableData requires provided context!");
  }

  return data;
}

export function MyTable<T>(props: T_TableProps<T>) {
  const {
    renderArr: arr = [],
    columns = [],
    className,

    headerClassName,
    columnClassName,
    footerClassName,

    rowProps: onRowProps,
  } = props;

  const selfRef = useRef<HTMLDivElement>(null);

  // const [page, setPage] = useState(0);
  // function nextPage() {
  //   setPage((i) => Math.max(i + 1));
  // }

  // function prevPage() {
  //   setPage((i) => Math.max(0, i - 1));
  // }

  const AIs = useSelectedIndexes();
  const keyboard = useKeyboardSignals(
    {
      "ctrl+a": () => AIs.selectRange(0, renderArr.length),
      escape: () => AIs.clear(),
      arrowup: () => {
        AIs.set(Math.max(0, AIs.lastIndex - 1));
      },
      arrowdown: () => {
        AIs.set(Math.min(renderArr.length - 1, AIs.lastIndex + 1));
      },
      pageup: () => {
        AIs.set(0);
      },
      pagedown: () => {
        AIs.set(renderArr.length - 1);
      },
      "shift+arrowup": () => {
        AIs.add(Math.max(0, Math.min(...AIs.list) - 1));
      },
      "shift+arrowdown": () => {
        AIs.add(Math.min(renderArr.length - 1, Math.max(...AIs.list) + 1));
      },
      "shift+pageup": () => {
        AIs.selectRange(0, AIs.lastIndex);
      },
      "shift+pagedown": () => {
        AIs.selectRange(AIs.lastIndex, renderArr.length - 1);
      },
    },
    selfRef.current
  );

  const rowRadius = getListRadius(AIs.list);

  function bindDataToE<EV = unknown>(e: EV, rowIndex: number): T_ExpandEvents<EV, T> {
    return {
      ...e,

      activeIndexes: AIs,
      rowIndex,
      targeteditem: renderArr[rowIndex],
    };
  }

  function handleActiveIndexes(ri: number) {
    const isActive = AIs.isActive(ri);
    const ctrl = keyboard.ctrlKey();
    const shift = keyboard.shiftKey();

    if (ctrl && isActive) {
      AIs.remove(ri);
      return;
    }

    if (ctrl && !isActive) {
      AIs.add(ri);
      return;
    }

    if (shift) {
      AIs.selectRange(ri, AIs.lastIndex);
      return;
    }

    AIs.set(ri);
  }

  function handleRowClick(
    e: React.MouseEvent,
    index: number,
    props: T_RowProps<T> | null
  ) {
    handleActiveIndexes(index);

    const customE = bindDataToE(e, index);
    if (!props?.onClick) return;

    props.onClick(customE);
  }

  function handleRowDoubleClick(
    e: React.MouseEvent,
    index: number,
    props: T_RowProps<T> | null
  ) {
    const customE = bindDataToE(e, index);
    if (!props?.onDoubleClick) return;

    props.onDoubleClick(customE);
  }

  function handleRowContextMenu(
    e: React.MouseEvent,
    index: number,
    props: T_RowProps<T> | null
  ) {
    if (!AIs.isActive(index)) {
      AIs.set(index);
    }

    const customE = bindDataToE(e, index);

    if (!props?.onContextMenu) return;

    props.onContextMenu(customE);
  }

  const renderArr = useMemo(() => arr, [arr]);
  const renderCol = useMemo(() => columns, [columns]);

  const headers = renderCol.map(
    ({ header, render: _, style, width, className, ...rest }) => ({
      ...getWidthAndMergeWithDefaults(width, { style, className }),
      children: header,
      ...rest,
    })
  );

  return (
    <TableContext.Provider value={{ activeIndexes: AIs }}>
      <div className={merge(CLSS.t, className)} ref={selfRef} tabIndex={0}>
        <div className="section-body overflow-y-scroll flex-1">
          <div className={merge(CLSS.hr, headerClassName)}>
            {headers.map(({ children, className, ...rest }, i) => (
              <div
                {...rest}
                className={merge(CLSS.hrc, className, columnClassName)}
                key={"h-col" + i}
              >
                {children}
              </div>
            ))}
          </div>
          {renderArr.map((item, rowIndex) => {
            const classModifier = [];

            if (rowIndex % 2 === 1) {
              classModifier.push("bg-base-content/3");
            }

            if (AIs.isActive(rowIndex)) {
              classModifier.push("bg-primary/30! active");
            }

            classModifier.push(rowRadius[rowIndex] ?? "");

            const iProps = onRowProps ? onRowProps(item, rowIndex) : null;

            return (
              <div
                className={merge(CLSS.r, iProps?.className, ...classModifier)}
                onClick={(e) => handleRowClick(e, rowIndex, iProps)}
                onDoubleClickCapture={(e) => handleRowDoubleClick(e, rowIndex, iProps)}
                onContextMenu={(e) => handleRowContextMenu(e, rowIndex, iProps)}
                key={"r-" + rowIndex}
                tabIndex={0}
              >
                {columns.map(({ className, render, style, width, ...rest }, colIndex) => (
                  <div
                    {...getWidthAndMergeWithDefaults(width, {
                      className: merge(CLSS.rc, className, columnClassName),
                      style,
                    })}
                    {...rest}
                    key={"r-col-" + colIndex}
                  >
                    <div className={merge(CLSS.rccw, "")}>{render(item, rowIndex)}</div>
                  </div>
                ))}
              </div>
            );
          })}
        </div>
        <div className={merge(CLSS.fr, footerClassName)}>
          {/* <div className="flex aictr jcctr gap-4 *:w-10 *:h-10 *:rounded-full">
            <Button onClick={prevPage}>
              <Icon name="chevron_left" />
            </Button>

            {Array(10)
              .fill(0)
              .map((_, page) => {
                return <Button>{page + 1}</Button>;
              })}

            <Button onClick={nextPage}>
              <Icon name="chevron_right" />
            </Button>
          </div>
          <div className="h-4"></div> */}
          <div>
            <i className="text-sm">
              Showing {renderArr.length} out of {renderArr.length} entries
            </i>
          </div>
        </div>
      </div>
    </TableContext.Provider>
  );
}
