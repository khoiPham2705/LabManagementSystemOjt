import IAMService from "./iam";
import PatientsService from "./patients";
import InstrumentsService from "./reagents";
import WarehouseService from "./warehouse";

import type { I_IAMService } from "./iam/type";
import type { I_PatientService } from "./patients/type";
import type { I_WarehouseService } from "./warehouse/type";
import type { I_InstrumentService } from "./reagents/type";
import type { I_TestOrderService } from "./test-orders/type";
import TestOrderService from "./test-orders";

export interface I_DataProvider {
  auth: I_IAMService;
  instrument: I_InstrumentService;
  patients: I_PatientService;
  warehouse: I_WarehouseService;
  test_orders: I_TestOrderService;
}

export class DataProvider implements I_DataProvider {
  auth: I_IAMService;
  instrument: I_InstrumentService;
  patients: I_PatientService;
  warehouse: I_WarehouseService;
  test_orders: I_TestOrderService;

  constructor() {
    this.auth = new IAMService("http://localhost:5000/api");
    this.instrument = new InstrumentsService("http://localhost:8082");
    this.patients = new PatientsService("http://localhost:5002");
    this.warehouse = new WarehouseService("http://localhost:8083");
    this.test_orders = new TestOrderService("http://localhost:5003");
  }
}
