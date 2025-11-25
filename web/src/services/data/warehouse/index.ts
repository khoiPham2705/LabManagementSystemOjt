import { StatusableService } from "@services/utils";
import type {
  I_WarehouseService,
  T_ConfigProps,
  T_Instrument,
  T_InstrumentConfig,
  T_InstrumentModeProps,
  T_InstrumentProps,
} from "./type";

export default class WarehouseProvider
  extends StatusableService
  implements I_WarehouseService
{
  async getAllInstruments(): Promise<T_Instrument[]> {
    const res = await this.requester.get<{ content: T_Instrument[] }>("/instruments");
    return res.data.content;
  }

  async createInstrument(props: T_InstrumentProps): Promise<{ message: string }> {
    const res = await this.requester.post("/instruments", props);
    return res.data;
  }

  async editInstrument(
    id: string,
    props: T_InstrumentProps
  ): Promise<{ message: string }> {
    const res = await this.requester.patch("/instruments/" + id, props);
    return res.data;
  }

  async changeInstrumentMode(
    id: string,
    props: T_InstrumentModeProps
  ): Promise<{ message: string }> {
    const res = await this.requester.post(`/instruments/${id}/change-mode`, props);
    return res.data;
  }

  async getAllConfigs(): Promise<T_InstrumentConfig[]> {
    const res = await this.requester.get<{ content: T_InstrumentConfig[] }>("/configs");
    return res.data.content;
  }

  async createConfig(props: T_ConfigProps): Promise<T_InstrumentConfig> {
    const res = await this.requester.post<T_InstrumentConfig>("/configs", props);
    return res.data;
  }

  async editConfig(
    id: string,
    props: Partial<T_ConfigProps>
  ): Promise<T_InstrumentConfig> {
    const res = await this.requester.patch<T_InstrumentConfig>(`/configs/${id}`, props);
    return res.data;
  }

  async deleteConfig(id: string): Promise<{ message: string }> {
    const res = await this.requester.delete<{ message: string }>(`/configs/${id}`);
    return res.data;
  }
}
