import TopNavigationBar from "@components/panels/main/TopNavigationBar";

export default function MainPanel(props: React.PropsWithChildren) {
  return (
    <div className="flex-1 p-4 bg-base-200">
      <div className="flex-1 flex coll w-full h-full bg-base-100 rounded-2xl pt-2">
        <TopNavigationBar />
        {props.children}
      </div>
    </div>
  );
}
