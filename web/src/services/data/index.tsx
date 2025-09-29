import IAMProvider from "./iam";

import type { I_IAMProvider } from "./iam/type";

export interface I_DataProvider {
  auth: I_IAMProvider;
}

export class DataProvider implements I_DataProvider {
  auth: I_IAMProvider;

  constructor() {
    this.auth = new IAMProvider("http://localhost:5000/api/auth");
  }
}
