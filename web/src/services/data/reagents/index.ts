import type {
  I_InstrumentService,
  T_AnalysisProps,
  T_CatalogNumber,
  T_LotNumber,
  T_Manufacturer,
  T_ReagentInfo,
  T_ReagentProps,
  T_VendorInfo,
} from "./type";

import { StatusableService } from "@services/utils";

export default class InstrumentProvider extends StatusableService implements I_InstrumentService {
  constructor(serverOrigin: string) {
    super(serverOrigin);
  }

  async getAllCatalogs(): Promise<T_CatalogNumber[]> {
    const res = await this.requester.get<T_CatalogNumber[]>("/catalogNumbers");
    return res.data;
  }

  async getAllVendors(): Promise<T_VendorInfo[]> {
    const res = await this.requester.get<T_VendorInfo[]>("/vendors");
    return res.data;
  }

  async getAllManufacturers(): Promise<T_Manufacturer[]> {
    const res = await this.requester.get<T_Manufacturer[]>("/manufacturers");
    return res.data;
  }

  async getAllLotNumbers(): Promise<T_LotNumber[]> {
    const res = await this.requester.get<T_LotNumber[]>("/lotNumbers");
    return res.data;
  }

  async getAllAgents(query?: string) {
    const res = await this.requester.get<{ content: T_ReagentInfo[] }>("/reagents?size=100", {
      params: { searchTerm: query ?? "" },
    });

    return res.data.content;
  }

  async createReagent(props: T_ReagentProps): Promise<{ message: string }> {
    const { data } = await this.requester.post("/reagents", props);
    return data;
  }

  async editReagent(id: string, props: T_ReagentProps): Promise<{ message: string }> {
    const { data } = await this.requester.patch("/reagents/" + id, props);
    return data;
  }

  async submitAnalysis(props: T_AnalysisProps) {
    const { data } = await this.requester.post("/blood-analyses", props);
    return data;
  }
}
