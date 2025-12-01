import type { StatusableService } from "@services/utils";
import type { T_ReagentInfo } from "../reagents/type";

type T_Reagent = T_ReagentInfo;

export type T_LastModeChange = {
  previous: string | null;
  newMode: string;
  reason: string;
  user: string | null;
  time: string;
};

export type T_InstrumentConfig = {
  id: string;
  configCode: string;
  name: string;
  description: string;
  value: string;
  createdAt: string;
  updatedAt: string;
  createdBy: string | null;
  updatedBy: string | null;
};

export type T_Instrument = {
  id: string;
  instrumentCode: string;
  name: string;
  status: string;
  reagentIds: string[];
  configurationIds: string[];
  reagents: T_Reagent[];
  configurations: T_InstrumentConfig[];
  lastModeChange: T_LastModeChange;
  createdAt: string;
  updatedAt: string;
  createdBy: string | null;
  updatedBy: string | null;
};

export type T_ConfigProps = {
  name: string;
  description: string;
  value: string;
};

export type T_InstrumentProps = {
  name: string;
  status: string;
  reagentIds: string;
  configurations: string;
};

export type T_InstrumentModeProps = {
  mode: string;
  reason: string;
};

export interface I_WarehouseService extends StatusableService {
  getAllInstruments(): Promise<T_Instrument[]>;
  createInstrument(props: T_InstrumentProps): Promise<{ message: string }>;
  editInstrument(id: string, props: T_InstrumentProps): Promise<{ message: string }>;
  changeInstrumentMode(id: string, props: T_InstrumentModeProps): Promise<any>;

  getAllConfigs(): Promise<T_InstrumentConfig[]>;
  createConfig(props: T_ConfigProps): Promise<T_InstrumentConfig>;
  editConfig(id: string, props: Partial<T_ConfigProps>): Promise<T_InstrumentConfig>;

  deleteConfig(id: string): Promise<{ message: string }>;
}
