import MainPanel from "@layouts/app/main";
import SidePanel from "@layouts/app/side";
import ApplicationRoutes from "@routes/index";

function App() {
  return (
    <div className="flex w-full h-full">
      <SidePanel />
      <MainPanel>
        <ApplicationRoutes />
      </MainPanel>
    </div>
  );
}

export default App;
