import IAMService from "./iam";
import PatientsService from "./patients";
import MedicalRecordsService from "./medical-records";
import InstrumentsService from "./reagents";
import WarehouseService from "./warehouse";

import type { I_IAMService } from "./iam/type";
import type { I_PatientService } from "./patients/type";
import type { I_MedicalRecordService } from "./medical-records/type";
import type { I_WarehouseService } from "./warehouse/type";
import type { I_InstrumentService } from "./reagents/type";
import type { I_TestOrderService } from "./test-orders/type";
import TestOrderService from "./test-orders";

export interface I_DataProvider {
  auth: I_IAMService;
  instrument: I_InstrumentService;
  patients: I_PatientService;
  medical_records: I_MedicalRecordService;
  warehouse: I_WarehouseService;
  test_orders: I_TestOrderService;
}

export class DataProvider implements I_DataProvider {
  auth: I_IAMService;
  instrument: I_InstrumentService;
  patients: I_PatientService;
  medical_records: I_MedicalRecordService;
  warehouse: I_WarehouseService;
  test_orders: I_TestOrderService;

  constructor() {
    // API Gateway - Single entry point for all services
    // Use environment variable if available, otherwise default to deployed URL
    const API_GATEWAY = import.meta.env.VITE_API_GATEWAY_URL || "https://api-gateway-1043192611700.asia-southeast1.run.app";

    this.auth = new IAMService(`${API_GATEWAY}/api`);
    this.instrument = new InstrumentsService(`${API_GATEWAY}/api/instruments`);
    this.patients = new PatientsService(`${API_GATEWAY}/api/patients`);
    this.medical_records = new MedicalRecordsService(
      `${API_GATEWAY}/api/medical-records`
    );
    this.warehouse = new WarehouseService(`${API_GATEWAY}/api/warehouses`);
    this.test_orders = new TestOrderService(`${API_GATEWAY}/api/test-orders`);
    this.auth.getAllUsers();
  }
}
