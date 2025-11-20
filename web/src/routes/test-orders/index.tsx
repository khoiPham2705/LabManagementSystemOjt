import { useAppData } from "@services/data/context";

import { CustomRouteElement } from "@utils/routes";

import { Route, Routes, useParams } from "react-router";

import ListRender from "./render";
import { DetailsRender } from "./details";

export default function TestOrdersRouteItem() {
  return (
    <>
      <Routes>
        <Route path="/:id" element={<TestOrderDetails />} />
        <Route path="/" element={<TestOrdersRender />} />
      </Routes>
    </>
  );
}

function TestOrdersRender() {
  const { test_orders } = useAppData();

  async function loader() {
    return test_orders.getAllTestOrders();
  }

  return <CustomRouteElement element={<ListRender />} loader={loader} />;
}

function TestOrderDetails() {
  const { test_orders } = useAppData();
  const { id = "" } = useParams();

  async function loader() {
    return test_orders.getTestOrder(id);
  }

  return <CustomRouteElement element={<DetailsRender />} loader={loader} />;
}
