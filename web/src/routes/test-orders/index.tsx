import { useAppData } from "@services/data/context";

import { CustomRouteElement } from "@utils/routes";
import { AppHeader } from "@utils/header";

import ListRender from "./render";

export default function TestOrdersRouteItem() {
  return (
    <>
      <AppHeader title="Test Orders" description="System test orders" icon="experiment" />
      <TestOrdersRender />
    </>
  );
}

function TestOrdersRender() {
  const { test_orders } = useAppData();

  async function loader() {
    return test_orders.getAllTestOrders();
  }

  return (
    <>
      <CustomRouteElement element={<ListRender />} loader={loader} />
    </>
  );
}
