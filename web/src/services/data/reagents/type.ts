export type T_Manufacturer = {
  id: string;
  manufacturer: string;
};

export type T_CatalogNumber = {
  id: string;
  catalogNumber: string;
};

export type T_LotNumber = {
  id: string;
  lotNumber: string;
};

export type T_Vendor = {
  id: string;
  vendorCode: string;
  vendorName: string;
  contact: string;
};

export interface T_ReagentInfo {
  id: string;
  reagentCode: string;
  name: string;
  description: string;

  manufacturer: T_Manufacturer | null;
  catalogNumber: T_CatalogNumber | null;
  lotNumber: T_LotNumber | null;

  expirationDate: string; // ISO date string

  vendor: T_Vendor;
  vendorId: string;

  catalogNumberId: string | null;
  manufacturerId: string | null;
  lotNumberId: string | null;

  createdAt: string; // ISO timestamp
  updatedAt: string; // ISO timestamp

  createdBy: string | null;
  updatedBy: string | null;
}

export type T_ReagentProps = {
  name: string;
  description: string;
  catalogNumberId: string;
  manufacturerId: string;
  lotNumberId: string;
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

export type T_AnalysisProps = {
  orderId: string;
  testType: string;
  value: string;
  instrumentId: string;
  reagentId: string;
  quantityUsed: string;
  unitOfMeasureId: string;
};

export interface I_InstrumentService {
  getAllAgents(query?: string): Promise<T_ReagentInfo[]>;

  createReagent(props: T_ReagentProps): Promise<T_Message>;
  editReagent(id: string, props: T_ReagentProps): Promise<T_Message>;

  getAllVendors(): Promise<T_VendorInfo[]>;
  getAllManufacturers(): Promise<T_Manufacturer[]>;
  getAllLotNumbers(): Promise<T_LotNumber[]>;
  getAllCatalogs(): Promise<T_CatalogNumber[]>;

  submitAnalysis(props: T_AnalysisProps): Promise<any>;
}
