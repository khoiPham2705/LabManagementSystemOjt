import { useState } from "react";

import ComingSoonPanel from "@layouts/others/ComingSoon";

function App() {
  const [count, setCount] = useState(0);

  return (
    <div className="app-wrapper">
      <ComingSoonPanel />
    </div>
  );
}

export default App;
