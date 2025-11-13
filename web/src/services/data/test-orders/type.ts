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

export interface I_TestOrderService extends StatusableService {
  getAllTestOrders(): Promise<T_TestOrderDetails[]>;
}
