import IAMProvider from "./iam";
import PatientsService from "./patients";
import InstrumentProvider from "./reagents";
import WarehouseProvider from "./warehouse";

import type { I_IAMProvider } from "./iam/type";
import type { I_PatientService } from "./patients/type";
import type { I_WarehouseProvider } from "./warehouse/type";
import type { I_InstrumentProvider } from "./reagents/type";

export interface I_DataProvider {
  auth: I_IAMProvider;
  instrument: I_InstrumentProvider;
  patients: I_PatientService;
  warehouse: I_WarehouseProvider;
}

export class DataProvider implements I_DataProvider {
  auth: I_IAMProvider;
  instrument: I_InstrumentProvider;
  patients: I_PatientService;
  warehouse: I_WarehouseProvider;

  constructor() {
    this.auth = new IAMProvider("http://localhost:5000/api");
    this.instrument = new InstrumentProvider("http://localhost:8082");
    this.patients = new PatientsService("http://localhost:5002");
    this.warehouse = new WarehouseProvider("http://localhost:8083");
  }
}
