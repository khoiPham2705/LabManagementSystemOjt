import IAMProvider from "./iam";
import InstrumentProvider from "./reagents";

import type { I_IAMProvider } from "./iam/type";
import type { I_InstrumentProvider } from "./reagents/type";
import PatientsService from "./patients";
import type { I_PatientService } from "./patients/type";

export interface I_DataProvider {
  auth: I_IAMProvider;
  instrument: I_InstrumentProvider;
  patients: I_PatientService;
}

export class DataProvider implements I_DataProvider {
  auth: I_IAMProvider;
  instrument: I_InstrumentProvider;
  patients: I_PatientService;

  constructor() {
    this.auth = new IAMProvider("http://localhost:5000/api");
    this.instrument = new InstrumentProvider("http://localhost:8082");
    this.patients = new PatientsService("http://localhost:5002");
  }
}
