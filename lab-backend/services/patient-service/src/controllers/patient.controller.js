import * as patientService from "../services/patient.service.js";

// Create
export const createPatient = async (req, res) => {
  try {
    const patient = await patientService.createPatientService(req.body);
    res.status(201).json(patient);
  } catch (err) {
    res.status(400).json({ error: err.message });
  }
};

// Get all
export const getAllPatients = async (req, res) => {
  try {
    const patients = await patientService.getAllPatientsService();
    res.json(patients);
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
};

// Get by ID
export const getPatientById = async (req, res) => {
  try {
    const patient = await patientService.getPatientByIdService(req.params.id);
    res.json(patient);
  } catch (err) {
    res.json("Patient not found");
    res.status(404).json({ error: err.message });
  }
};

// Update
export const updatePatient = async (req, res) => {
  try {
    const patient = await patientService.updatePatientService(req.params.id, req.body);
    res.json(patient);
  } catch (err) {
    res.json("Patient not found");
    res.status(400).json({ error: err.message });
  }
};

// Delete
export const deletePatient = async (req, res) => {
  try {
    const result = await patientService.deletePatientService(req.params.id);
    res.json(result);
  } catch (err) {
    res.json("Patient not found");
    res.status(404).json({ error: err.message });
  }
};
