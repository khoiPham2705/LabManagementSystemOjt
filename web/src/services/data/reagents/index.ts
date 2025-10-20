import type { I_InstrumentProvider, T_ReagentInfo } from "./type";
import { StatusableService } from "@services/utils";

export default class InstrumentProvider
  extends StatusableService
  implements I_InstrumentProvider
{
  constructor(serverOrigin: string) {
    super(serverOrigin);
  }

  async getAllAgents() {
    const res = await this.requester.get<T_ReagentInfo[]>("/reagents");
    return res.data;
  }

  createAgent(): Promise<{ message: string }> {
    throw new Error("Method not implemented.");
  }
}
