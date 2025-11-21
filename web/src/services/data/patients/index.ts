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

  async getMedicalRecords(): Promise<T_MedicalRecord[]> {
    const data = await this.requester.get<{ records: T_MedicalRecord[] }>(
      "/medical-records?limit=100&sortBy=createdAt"
    );
    return data.data.records;
  }

  async createMedicalRecord(props: T_MedicalRecordProp): Promise<T_GenericRes> {
    const data = await this.requester.post("/medical-records", props);
    return data.data;
  }

  async editMedicalRecord(id: string, props: T_MedicalRecordProp): Promise<T_GenericRes> {
    const data = await this.requester.post("/medical-records/" + id, props);
    return data.data;
  }

  async getMedicalRecordsFromPatient(code: string): Promise<T_MedicalRecord[]> {
    const data = await this.getMedicalRecords();
    return data.filter((patient) => patient.patientCode === code);
  }

  async getPatientFromCode(code: string): Promise<T_PatientDetails> {
    const data = await this.requester.get<T_PatientDetails>("/patients/code/" + code);
    return data.data;
  }

  async getPatientFromId(id: string): Promise<T_PatientDetails> {
    const data = await this.requester.get<T_PatientDetails>("/patients/" + id);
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
