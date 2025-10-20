import IAMProvider from "./iam";
import InstrumentProvider from "./reagents";

import type { I_IAMProvider } from "./iam/type";
import type { I_InstrumentProvider } from "./reagents/type";

export interface I_DataProvider {
  auth: I_IAMProvider;
  instrument: I_InstrumentProvider;
}

export class DataProvider implements I_DataProvider {
  auth: I_IAMProvider;
  instrument: I_InstrumentProvider;

  constructor() {
    this.auth = new IAMProvider("http://localhost:5000/api/auth");
    this.instrument = new InstrumentProvider("http://localhost:8082");
  }
}
