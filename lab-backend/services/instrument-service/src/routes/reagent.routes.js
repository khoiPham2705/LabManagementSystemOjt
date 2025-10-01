import { Router } from "express";
import {
  createReagent,
  getReagents,
  getReagentById,
  updateReagent,
  deleteReagent,
} from "../controllers/reagentController.js";

const router = Router();

/**
 * @swagger
 * tags:
 *   name: Reagents
 *   description: Reagent management
 */

/**
 * @swagger
 * /reagent:
 *   post:
 *     summary: Create a new reagent
 *     tags: [Reagents]
 *     requestBody:
 *       required: true
 *       content:
 *         application/json:
 *           schema:
 *             type: object
 *             properties:
 *               name:
 *                 type: string
 *               description:
 *                 type: string
 *               catalogNumber:
 *                 type: string
 *               manufacturer:
 *                 type: string
 *     responses:
 *       201:
 *         description: Reagent created
 */
router.post("/", createReagent);

/**
 * @swagger
 * /reagent:
 *   get:
 *     summary: Get all reagents
 *     tags: [Reagents]
 *     responses:
 *       200:
 *         description: List of reagents
 */
router.get("/", getReagents);

/**
 * @swagger
 * /reagent/{id}:
 *   get:
 *     summary: Get a reagent by ID
 *     tags: [Reagents]
 *     parameters:
 *       - in: path
 *         name: id
 *         required: true
 *         schema:
 *           type: string
 *     responses:
 *       200:
 *         description: Reagent details
 *       404:
 *         description: Reagent not found
 */
router.get("/:id", getReagentById);

/**
 * @swagger
 * /reagent/{id}:
 *   patch:
 *     summary: Update a reagent
 *     tags: [Reagents]
 *     parameters:
 *       - in: path
 *         name: id
 *         required: true
 *         schema:
 *           type: string
 *     requestBody:
 *       required: true
 *       content:
 *         application/json:
 *           schema:
 *             type: object
 *             properties:
 *               name:
 *                 type: string
 *               description:
 *                 type: string
 *               catalogNumber:
 *                 type: string
 *               manufacturer:
 *                 type: string
 *     responses:
 *       200:
 *         description: Reagent updated
 *       404:
 *         description: Reagent not found
 */
router.patch("/:id", updateReagent);

/**
 * @swagger
 * /reagent/{id}:
 *   delete:
 *     summary: Delete a reagent
 *     tags: [Reagents]
 *     parameters:
 *       - in: path
 *         name: id
 *         required: true
 *         schema:
 *           type: string
 *     responses:
 *       200:
 *         description: Reagent deleted
 *       404:
 *         description: Reagent not found
 */
router.delete("/:id", deleteReagent);

export default router;
