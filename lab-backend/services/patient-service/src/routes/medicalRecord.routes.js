// routes/medicalRecord.routes.js
import express from "express";
import * as medicalRecordController from "../controllers/medicalRecord.controller.js";

const router = express.Router();

/**
 * @swagger
 * tags:
 *   name: MedicalRecords
 *   description: Medical Record management API
 */

/**
 * @swagger
 * /medical-records:
 *   post:
 *     summary: Create a new medical record
 *     tags: [MedicalRecords]
 *     requestBody:
 *       required: true
 *       content:
 *         application/json:
 *           schema:
 *             type: object
 *             required:
 *               - patientId
 *               - diagnosis
 *             properties:
 *               patientId:
 *                 type: string
 *               diagnosis:
 *                 type: string
 *               clinicalNotes:
 *                 type: string
 *               testResults:
 *                 type: array
 *                 items:
 *                   type: object
 *                   properties:
 *                     testName:
 *                       type: string
 *                     value:
 *                       type: string
 *                     referenceRange:
 *                       type: string
 *                     interpretation:
 *                       type: string
 *                     instrumentUsed:
 *                       type: string
 *                     reagentBatch:
 *                       type: string
 *                     reagentLot:
 *                       type: string
 *             example:
 *               patientId: "64f2a1b8c6b5a7d9c1234567"
 *               diagnosis: "Diabetes Type 2"
 *               clinicalNotes: "Patient reports fatigue after meals"
 *               testResults:
 *                 - testName: "Blood Sugar"
 *                   value: "7.2 mmol/L"
 *                   referenceRange: "3.9 - 6.1 mmol/L"
 *                   interpretation: "High"
 *                   instrumentUsed: "Accu-Chek Analyzer"
 *                   reagentBatch: "RB-20230925"
 *                   reagentLot: "LOT12345"
 *     responses:
 *       201:
 *         description: Medical record created successfully
 */
router.post("/", medicalRecordController.createRecord);

/**
 * @swagger
 * /medical-records:
 *   get:
 *     summary: Get all medical records (with filter, search, sort, pagination)
 *     tags: [MedicalRecords]
 *     parameters:
 *       - in: query
 *         name: page
 *         schema:
 *           type: integer
 *         description: Page number
 *       - in: query
 *         name: limit
 *         schema:
 *           type: integer
 *         description: Number of records per page
 *       - in: query
 *         name: search
 *         schema:
 *           type: string
 *         description: Search by patientId, patient name or date of visit
 *       - in: query
 *         name: sortBy
 *         schema:
 *           type: string
 *           enum: [patientId, diagnosis, dateOfVisit, name, age]
 *         description: Field to sort by
 *       - in: query
 *         name: sortOrder
 *         schema:
 *           type: string
 *           enum: [asc, desc]
 *         description: Sort order (asc or desc)
 *       - in: query
 *         name: startDate
 *         schema:
 *           type: string
 *           format: date
 *         description: Filter records from this date (yyyy-mm-dd)
 *       - in: query
 *         name: endDate
 *         schema:
 *           type: string
 *           format: date
 *         description: Filter records up to this date (yyyy-mm-dd)
 *       - in: query
 *         name: testName
 *         schema:
 *           type: string
 *         description: Filter by test name (e.g., Blood Sugar, Cholesterol)
 *       - in: query
 *         name: instrument
 *         schema:
 *           type: string
 *         description: Filter by instrument used
 *     responses:
 *       200:
 *         description: List of medical records
 */
router.get("/", medicalRecordController.getAllRecords);




/**
 * @swagger
 * /medical-records/record/{recordId}:
 *   get:
 *     summary: Get medical record by ID
 *     tags: [MedicalRecords]
 *     parameters:
 *       - in: path
 *         name: recordId
 *         required: true
 *         schema:
 *           type: string
 *         description: Medical record ID
 *     responses:
 *       200:
 *         description: Medical record detail
 *       404:
 *         description: Medical record not found
 */
router.get("/record/:recordId", medicalRecordController.getRecordById);

/**
 * @swagger
 * /medical-records/patient/{patientId}:
 *   get:
 *     summary: Get all medical records for a patient
 *     tags: [MedicalRecords]
 *     parameters:
 *       - in: path
 *         name: patientId
 *         required: true
 *         schema:
 *           type: string
 *         description: Patient ID
 *       - in: query
 *         name: startDate
 *         schema:
 *           type: string
 *           format: date
 *         description: Filter records from this date (yyyy-mm-dd)
 *       - in: query
 *         name: endDate
 *         schema:
 *           type: string
 *           format: date
 *         description: Filter records up to this date (yyyy-mm-dd)
 *       - in: query
 *         name: testName
 *         schema:
 *           type: string
 *         description: Filter by test name (e.g., Blood Sugar, Cholesterol)
 *       - in: query
 *         name: instrument
 *         schema:
 *           type: string
 *         description: Filter by instrument used
 *     responses:
 *       200:
 *         description: List of medical records for the patient
 *       404:
 *         description: Patient not found
 */
router.get("/patient/:patientId", medicalRecordController.getRecordDetail);

/**
 * @swagger
 * /medical-records/{id}:
 *   put:
 *     summary: Update medical record by ID
 *     tags: [MedicalRecords]
 *     parameters:
 *       - in: path
 *         name: id
 *         schema:
 *           type: string
 *         required: true
 *         description: Medical record ID
 *     requestBody:
 *       required: true
 *       content:
 *         application/json:
 *           schema:
 *             type: object
 *             properties:
 *               diagnosis:
 *                 type: string
 *               clinicalNotes:
 *                 type: string
 *               testResults:
 *                 type: array
 *                 items:
 *                   type: object
 *                   properties:
 *                     testName:
 *                       type: string
 *                     value:
 *                       type: string
 *                     referenceRange:
 *                       type: string
 *                     interpretation:
 *                       type: string
 *                     instrumentUsed:
 *                       type: string
 *                     reagentBatch:
 *                       type: string
 *                     reagentLot:
 *                       type: string
 *             example:
 *               diagnosis: "Hypertension"
 *               clinicalNotes: "Patient feels dizzy frequently"
 *               testResults:
 *                 - testName: "Blood Pressure"
 *                   value: "150/95 mmHg"
 *                   referenceRange: "90/60 - 120/80 mmHg"
 *                   interpretation: "High"
 *                   instrumentUsed: "BP Monitor"
 *                   reagentBatch: "RB-20231001"
 *                   reagentLot: "LOT67890"
 *     responses:
 *       200:
 *         description: Medical record updated successfully
 *       404:
 *         description: Record not found
 */
router.put("/:id", medicalRecordController.updateRecord);

/**
 * @swagger
 * /medical-records/{id}:
 *   delete:
 *     summary: Delete medical record by ID
 *     tags: [MedicalRecords]
 *     parameters:
 *       - in: path
 *         name: id
 *         schema:
 *           type: string
 *         required: true
 *         description: Medical record ID
 *     responses:
 *       200:
 *         description: Medical record deleted successfully
 *       404:
 *         description: Record not found
 */
router.delete("/:id", medicalRecordController.deleteRecord);

export default router;
