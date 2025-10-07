import Patient from "../models/Patient.js";

// Create
export const createPatientService = async (data) => {
    const patient = new Patient(data);
    return await patient.save();
};

// Get all
export const getAllPatientsService = async () => {
    return await Patient.find();
};

// Get patient by id
export const getPatientByIdService = async (id) => {
    const patient = await Patient.findById(id);
    if (!patient) throw new Error("Patient not found");
    return patient;
};

// Update
export const updatePatientService = async (id, data) => {
    const patient = await Patient.findByIdAndUpdate(id, data, { new: true, runValidators: true });
    if (!patient) throw new Error("Patient not found");
    return patient;
};

// Delete
export const deletePatientService = async (id) => {
    const patient = await Patient.findByIdAndDelete(id);
    if (!patient) throw new Error("Patient not found");
    return { message: "Deleted successfully" };
};
