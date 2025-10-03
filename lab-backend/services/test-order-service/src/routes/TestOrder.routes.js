import express from "express";
import * as testOrderController from "../controllers/TestOrderController.js";

const router = express.Router();

/**
 * @swagger
 * tags:
 *   name: TestOrders
 *   description: Patient Test Order management API
 */

/**
 * @swagger
 * /test-orders:
 *   post:
 *     summary: Create a new test order
 *     tags: [TestOrders]
 *     requestBody:
 *       required: true
 *       content:
 *         application/json:
 *           schema:
 *             type: object
 *             required:
 *               - patientId
 *               - testTypes
 *             properties:
 *               patientId:
 *                 type: string
 *                 description: ID of the patient
 *               testTypes:
 *                 type: array
 *                 items:
 *                   type: string
 *                 example: ["Blood Sugar", "Cholesterol"]
 *               status:
 *                 type: string
 *                 enum: [Pending, Cancelled, Completed]
 *                 default: Pending
 *               runDate:
 *                 type: string
 *                 format: date-time
 *               runBy:
 *                 type: string
 *                 description: User who ran the test
 *             example:
 *               patientId: "64f2a1b8c6b5a7d9c1234567"
 *               testTypes: ["Blood Sugar", "Cholesterol"]
 *               status: "Pending"
 *               runDate: "2025-10-02T10:00:00Z"
 *               runBy: "doctor01"
 *     responses:
 *       201:
 *         description: Test order created successfully
 */
router.post("/", testOrderController.createTestOrder);

// /**
//  * @swagger
//  * /testOrders:
//  *   get:
//  *     summary: Get all test orders
//  *     tags: [TestOrders]
//  *     responses:
//  *       200:
//  *         description: List of test orders
//  */
// router.get("/", testOrderController.getAllTestOrders);


export default router;
