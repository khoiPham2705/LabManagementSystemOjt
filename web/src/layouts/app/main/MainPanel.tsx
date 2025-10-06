import TopNavigationBar from "@components/panels/main/TopNavigationBar";

export default function MainPanel(props: React.PropsWithChildren) {
  return (
    <div className="flex-1 p-2 bg-base-200">
      <div className="flex-1 flex coll w-full h-full bg-base-100 rounded-field pt-2 overflow-hidden">
        <TopNavigationBar />
        {props.children}
      </div>
    </div>
  );
}
