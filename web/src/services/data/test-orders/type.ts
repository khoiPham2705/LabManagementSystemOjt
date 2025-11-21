import type { StatusableService } from "@services/utils";

export type T_TestOrderDetails = {
  id: string;
  orderCode: string;
  patientCode: string;
  medicalRecordCode: string;
  patientName: string;
  gender: string;
  dateOfBirth: string;
  age: number;
  patientPhone: string;
  patientEmail: string;
  status: string;
  testTypes: string[];
  comments: any[];
  testResultIds: string[];
  createdBy: string;
  createdAt: string;
  updatedAt: string;
};

export type T_TestResultDetails = {
  id: string;
  resultCode: string;
  orderCode: string;
  testType: string;
  value: string;
  referenceRange: string;
  interpretation: string;
  instrumentUsed: any;
  reagentsUsed: T_ReagentsUsed[];
  createdBy: string;
  createdAt: string;
};

export type T_ReagentsUsed = {
  reagentName: string;
  reagentLot: string;
  quantityUsed: number;
  unitOfMeasure: string;
};

export type T_CatalogueDetails = {
  id: string;
  testCode: string;
  fullName: string;
  abbreviation: string;
  description: string;
  unitOfMeasure: string;
  active: boolean;
};

export interface I_TestOrderService extends StatusableService {
  getAllTestOrders(): Promise<T_TestOrderDetails[]>;

  getTestOrder(id: string): Promise<T_TestOrderDetails>;
  getTestResultsBatch(...id: string[]): Promise<T_TestResultDetails[]>;

  getTestCatalogues(cached: boolean): Promise<T_CatalogueDetails[]>;
  getTestCatalogue(code: string): T_CatalogueDetails | null;

  getPDFDownloadLink(id: string): string;
}
