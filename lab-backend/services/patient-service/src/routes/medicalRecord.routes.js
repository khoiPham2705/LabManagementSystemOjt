import express from "express";
import * as medicalRecordController from "../controllers/medicalRecord.controller.js";

const router = express.Router();

router.post("/", medicalRecordController.createRecord);
router.get("/", medicalRecordController.getAllRecords);
router.get("/:id", medicalRecordController.getRecordDetail);
router.put("/:id", medicalRecordController.updateRecord);
router.delete("/:id", medicalRecordController.deleteRecord);

export default router;