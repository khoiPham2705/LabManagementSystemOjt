export type T_PatientDetails = {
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

export interface I_PatientService {
  getPatient(id: string): Promise<T_PatientDetails>;
  getAllPatients(): Promise<T_PatientDetails[]>;
}
