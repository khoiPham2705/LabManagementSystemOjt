import { StatusableService } from "@services/utils";

import type {
  I_PatientService,
  T_GenericRes,
  T_MedicalRecord,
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

  async getMedicalRecords(): Promise<T_MedicalRecord[]> {
    const data = await this.requester.get<{ records: T_MedicalRecord[] }>(
      "/medical-records"
    );
    return data.data.records;
  }

  async getMedicalRecordsFromPatient(code: string): Promise<T_MedicalRecord[]> {
    const data = await this.getMedicalRecords();
    return data.filter((patient) => patient.patientCode === code);
  }

  async getPatient(id: string): Promise<T_PatientDetails> {
    const data = await this.requester.get<T_PatientDetails>("/patients/code/" + id);
    return data.data;
  }

  async createPatient(props: T_PatientProps): Promise<T_GenericRes> {
    const data = await this.requester.post<T_GenericRes>("/patients", props);
    return data.data;
  }

  async getAllPatients(): Promise<T_PatientDetails[]> {
    const data = await this.requester.get<T_PatientDetails[]>("/patients");
    return data.data;
  }

  async editPatient(id: string, props: T_PatientProps): Promise<T_GenericRes> {
    const data = await this.requester.post<T_GenericRes>("/patients/" + id, props);
    return data.data;
  }
}
