import { StatusableService } from "@services/utils";
import type { I_TestOrderService, T_TestOrderDetails } from "./type";

export default class TestOrderService
  extends StatusableService
  implements I_TestOrderService
{
  async getAllTestOrders(): Promise<T_TestOrderDetails[]> {
    const data = await this.requester.get<{ records: T_TestOrderDetails[] }>(
      "/test-orders"
    );

    return data.data.records;
  }
}
