import TopNavigationBar from "@components/panels/main/TopNavigationBar";

export default function MainPanel(props: React.PropsWithChildren) {
  return (
    <div className="flex-1 flex coll">
      <TopNavigationBar />
      {props.children}
    </div>
  );
}
