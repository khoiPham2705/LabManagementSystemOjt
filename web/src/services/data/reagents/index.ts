import type {
  I_InstrumentProvider,
  T_ReagentInfo,
  T_ReagentProps,
  T_VendorInfo,
} from "./type";
import { StatusableService } from "@services/utils";

export default class InstrumentProvider
  extends StatusableService
  implements I_InstrumentProvider
{
  constructor(serverOrigin: string) {
    super(serverOrigin);
  }

  async getAllVendors(): Promise<T_VendorInfo[]> {
    const res = await this.requester.get<T_VendorInfo[]>("/vendors");
    return res.data;
  }

  async getAllAgents(query?: string) {
    const res = await this.requester.get<{ content: T_ReagentInfo[] }>(
      "/reagents?size=100",
      {
        params: { searchTerm: query ?? "" },
      }
    );

    return res.data.content;
  }

  async createReagent(props: T_ReagentProps): Promise<{ message: string }> {
    const { data } = await this.requester.post("/reagents", props);
    return data;
  }
}
