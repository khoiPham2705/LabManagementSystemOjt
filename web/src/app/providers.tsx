import { BrowserRouter } from "react-router";

export default function AppProviderWrapper(props: React.PropsWithChildren) {
  return <BrowserRouter>{props.children}</BrowserRouter>;
}
