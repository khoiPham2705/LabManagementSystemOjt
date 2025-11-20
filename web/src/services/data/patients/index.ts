import { StatusableService } from "@services/utils";

import type {
  I_PatientService,
  T_GenericRes,
  T_MedicalRecord,
  T_MedicalRecordProp,
  T_PatientDetails,
  T_PatientProps,
} from "./type";

export default class PatientsService
  extends StatusableService
  implements I_PatientService
{
  constructor(origin: string) {
    super(origin);
  }

  async getPatient(id: string): Promise<T_PatientDetails> {
    const data = await this.requester.get<T_PatientDetails>("/code/" + id);
    return data.data;
  }

  async createPatient(props: T_PatientProps): Promise<T_GenericRes> {
    const data = await this.requester.post<T_GenericRes>("", props);
    return data.data;
  }

  async getAllPatients(): Promise<T_PatientDetails[]> {
    const data = await this.requester.get<T_PatientDetails[]>("");
    return data.data;
  }

  async editPatient(id: string, props: T_PatientProps): Promise<T_GenericRes> {
    const data = await this.requester.post<T_GenericRes>("/" + id, props);
    return data.data;
  }
}
