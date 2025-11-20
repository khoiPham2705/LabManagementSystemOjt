import { StatusableService } from "@services/utils";

import type {
  I_MedicalRecordService,
  T_GenericRes,
  T_MedicalRecord,
  T_MedicalRecordProp,
} from "./type";

export default class MedicalRecordsService
  extends StatusableService
  implements I_MedicalRecordService
{
  constructor(origin: string) {
    super(origin);
  }

  async getMedicalRecords(): Promise<T_MedicalRecord[]> {
    const data = await this.requester.get<{ records: T_MedicalRecord[] }>(
      "?limit=100&sortBy=createdAt"
    );
    return data.data.records;
  }

  async createMedicalRecord(props: T_MedicalRecordProp): Promise<T_GenericRes> {
    const data = await this.requester.post("", props);
    return data.data;
  }

  async editMedicalRecord(id: string, props: T_MedicalRecordProp): Promise<T_GenericRes> {
    const data = await this.requester.post("/" + id, props);
    return data.data;
  }

  async getMedicalRecordsFromPatient(code: string): Promise<T_MedicalRecord[]> {
    const data = await this.getMedicalRecords();
    return data.filter((record) => record.patientCode === code);
  }
}
