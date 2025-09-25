import express from "express";
import * as medicalRecordController from "../controllers/patient.controller.js";

router.post("/", medicalRecordController.createRecord);
router.get("/", medicalRecordController.getAllRecords);
router.get("/:id", medicalRecordController.getRecordDetail);
router.put("/:id", medicalRecordController.updateRecord);
router.delete("/:id", medicalRecordController.deleteRecord);

export default router;