import express from "express";
import * as medicalController from "../controllers/patient.controller.js";

router.post("/", medicalRecordController.createRecord);
router.get("/", medicalRecordController.getAllRecords);
router.get("/:id", medicalRecordController.getRecordById);
router.put("/:id", medicalRecordController.updateRecord);
router.delete("/:id", medicalRecordController.deleteRecord);

export default router;