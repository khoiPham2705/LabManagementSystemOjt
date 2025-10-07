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
 *     summary: Create a new patient test order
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
 *               comment:
 *                 type: array
 *                 items:
 *                   type: string
 *                 description: Comment for this test order
 *               runAt:
 *                 type: string
 *                 format: date-time
 *                 description: Date when the test was run
 *               runBy:
 *                 type: string
 *                 description: User who ran the test
 *             example:
 *               patientId: "68d89fbe61155b9970ddcc5f"
 *               testTypes: ["Blood Sugar", "Cholesterol"]
 *               status: "Pending"
 *               comment: ["Initial test"]
 *               runAt: "2025-10-02T10:00:00Z"
 *               runBy: "doctor01"
 *     responses:
 *       201:
 *         description: Test order created successfully
 */
router.post("/", testOrderController.createTestOrder);


/**
 * @swagger
 * /test-orders:
 *   get:
 *     summary: Get all patient test orders (with filter, search, sort, pagination)
 *     tags: [TestOrders]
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
 *         description: Search by patient name, phone or patientId
 *       - in: query
 *         name: sortBy
 *         schema:
 *           type: string
 *           enum: [createdAt, patientName, status]
 *         description: Field to sort by
 *       - in: query
 *         name: sortOrder
 *         schema:
 *           type: string
 *           enum: [asc, desc]
 *         description: Sort order
 *       - in: query
 *         name: status
 *         schema:
 *           type: string
 *           enum: [Pending, Cancelled, Completed]
 *         description: Filter by test order status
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
 *     responses:
 *       200:
 *         description: List of patient test orders
 */
router.get("/", testOrderController.getAllTestOrders);

/**
 * @swagger
 * /test-orders/{id}:
 *   get:
 *     summary: Get patient test order detail by ID
 *     tags: [TestOrders]
 *     parameters:
 *       - in: path
 *         name: id
 *         required: true
 *         schema:
 *           type: string
 *         description: Test order ID
 *     responses:
 *       200:
 *         description: Test order details retrieved successfully
 *       404:
 *         description: Test order not found
 */
router.get("/:id", testOrderController.getTestOrderDetail);

/**
 * @swagger
 * /test-orders/{id}:
 *   put:
 *     summary: Update an existing patient test order
 *     tags: [TestOrders]
 *     parameters:
 *       - in: path
 *         name: id
 *         required: true
 *         schema:
 *           type: string
 *         description: Test order ID
 *     requestBody:
 *       required: true
 *       content:
 *         application/json:
 *           schema:
 *             type: object
 *             properties:
 *               patientName:
 *                 type: string
 *               dateOfBirth:
 *                 type: string
 *                 format: date
 *               gender:
 *                 type: string
 *                 enum: [Male, Female]
 *               address:
 *                 type: string
 *               phone:
 *                 type: string
 *               email:
 *                 type: string
 *                 format: email
 *             example:
 *               patientName: "Nguyen Van CDEFGH"
 *               dateOfBirth: "2000-10-07"
 *               gender: "Female"
 *               address: "789 Tran Hung Dao"
 *               phone: "09023918233"
 *               email: "nguyenb@example.com"
 *     responses:
 *       200:
 *         description: Test order updated successfully
 *       400:
 *         description: Invalid input data
 *       404:
 *         description: Test order not found
 */
router.put("/:id", testOrderController.updateTestOrder);



/**
 * @swagger
 * /test-orders/{id}:
 *   delete:
 *     summary: Delete patient test order by ID
 *     tags: [TestOrders]
 *     parameters:
 *       - in: path
 *         name: id
 *         schema:
 *           type: string
 *         required: true
 *         description: Test order ID
 *     responses:
 *       200:
 *         description: Test order deleted successfully
 *       404:
 *         description: Test order not found
 */
router.delete("/:id", testOrderController.deleteTestOrder);


export default router;
