import { DynamicTextLogo } from "@components/shared/logos";
import { AppHeader } from "@utils/header";

type T_LoaderStyle = React.ReactNode;

type T_Props = React.PropsWithChildren<{
  showLogo?: boolean;
  loader?: T_LoaderStyle;
}>;

export default function LoadingPanel(props: T_Props) {
  const loadingClss =
    "" + // Line
    // "loading loading-spinner loading-xl scale-150";
    "special-loading w-84 h-64";

  return (
    <div className="h-full p-4 bg-base-100">
      <div className="h-full flex aictr jcctr coll gap-16 rounded-box">
        {!props.showLogo || <DynamicTextLogo width={240} />}
        <div className="flex gap-4">
          {props.loader ?? <div className={loadingClss}></div>}
        </div>
        {props.children ?? "Hang on tight! Fetching your data!"}
      </div>
    </div>
  );
}
