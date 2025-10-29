import { StatusableService } from "@services/utils";

import type { I_PatientService, T_PatientDetails } from "./type";

export default class PatientsService
  extends StatusableService
  implements I_PatientService
{
  constructor(origin: string) {
    super(origin);
  }

  getPatient(id: string): Promise<T_PatientDetails> {
    throw new Error("Method not implemented.");
  }

  async getAllPatients(): Promise<T_PatientDetails[]> {
    const { data } = await this.requester.get<T_PatientDetails[]>("/patients");
    return data;
  }
}
