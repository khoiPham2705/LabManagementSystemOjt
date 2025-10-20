export type T_ReagentInfo = {
  id: string;
  reagentCode: string;
  name: string;
  description: string;
  catalogNumber: string;
  manufacturer: string;
  lotNumber: string;
  expirationDate: string;
  createdAt: string;
  updatedAt: string;
};

type T_Message = {
  message: string;
};

export interface I_InstrumentProvider {
  getAllAgents(): Promise<T_ReagentInfo[]>;
  createAgent(): Promise<T_Message>;
}
