export type T_PatientDetails = {
  patientId: string;
  patientCode: string;
  fullName: string;
  dateOfBirth: string;
  gender: string;
  email: string;
  phone: string;
  address: string;
  lastTestDate: string;
  createdAt: string;
  updatedAt: string;
};

export type T_PatientProps = {
  fullName: string;
  dateOfBirth: string;
  gender: string;
  email: string;
  phone: string;
  address: string;
};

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

export interface I_PatientService {
  getPatientFromId(id: string): Promise<T_PatientDetails>;
  getPatientFromCode(code: string): Promise<T_PatientDetails>;
  getAllPatients(): Promise<T_PatientDetails[]>;

  createPatient(props: T_PatientProps): Promise<T_GenericRes>;
  editPatient(id: string, props: T_PatientProps): Promise<T_GenericRes>;
  getPatientFromCode(code: string): Promise<T_PatientDetails>;

  getMedicalRecords(): Promise<T_MedicalRecord[]>;
  createMedicalRecord(props: T_MedicalRecordProp): Promise<T_GenericRes>;
  editMedicalRecord(id: string, props: T_MedicalRecordProp): Promise<T_GenericRes>;
  getMedicalRecordsFromPatient(code: string): Promise<T_MedicalRecord[]>;
}
