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

export type T_ReagentProps = {
  name: string;
  description: string;
  catalogNumber: string;
  manufacturer: string;
  lotNumber: string;
  expirationDate: string;
  vendorId: string;
};

export type T_VendorInfo = {
  id: string;
  vendorCode: string;
  vendorName: string;
  contact: string;
};

type T_Message = {
  message: string;
};

export interface I_InstrumentProvider {
  getAllAgents(query?: string): Promise<T_ReagentInfo[]>;
  createReagent(props: T_ReagentProps): Promise<T_Message>;

  getAllVendors(): Promise<T_VendorInfo[]>;
}
