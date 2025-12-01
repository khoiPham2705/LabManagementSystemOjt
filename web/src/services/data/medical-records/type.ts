export type T_MedicalRecord = {
  medicalRecordCode: string;
  medicalRecordId: string;
  patientCode: string;
  fullName: string;
  visitDate: string;
  testResultIds: string[];
  diagnosis: string;
  clinicalNotes: string;
  deleted: boolean;

  updatedBy: string | null;
  createdAt: string;
  updatedAt: string;
};

export type T_GenericRes = { message: string; status: number };

export type T_MedicalRecordProp = {
  patientCode: string;
  visitDate: string;
  diagnosis: string;
  clinicalNotes: string;
};

export interface I_MedicalRecordService {
  getMedicalRecords(): Promise<T_MedicalRecord[]>;
  getMedicalRecordsFromPatient(code: string): Promise<T_MedicalRecord[]>;
  createMedicalRecord(props: T_MedicalRecordProp): Promise<T_GenericRes>;
  editMedicalRecord(id: string, props: T_MedicalRecordProp): Promise<T_GenericRes>;
}
