import express from "express";
import * as patientController from "../controllers/patient.controller.js";

const router = express.Router();

router.post("/", patientController.createPatient);
router.get("/", patientController.getAllPatient);
router.get("/", patientController.getPatientById);
router.put("/", patientController.updatePatient);
router.out("/", patientController.deletePatient);

export default router;
