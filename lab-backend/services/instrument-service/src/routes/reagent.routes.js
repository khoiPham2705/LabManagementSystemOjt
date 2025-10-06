import { Router } from "express";
import mongoose from "mongoose";
import {
  createReagent,
  getReagents,
  getReagentById,
  updateReagent,
  deleteReagent,
  getReagentsByIdsController,
} from "../controllers/reagentController.js";

const router = Router();

const validateObjectId = (req, res, next) => {
  if (!mongoose.Types.ObjectId.isValid(req.params.id)) {
    return res.status(400).json({ message: "Invalid ID format" });
  }
  next();
};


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
 *             $ref: '#/components/schemas/ReagentInput'
 *     responses:
 *       201:
 *         description: Reagent created
 *         content:
 *           application/json:
 *             schema:
 *               $ref: '#/components/schemas/Reagent'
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
 *         content:
 *           application/json:
 *             schema:
 *               type: array
 *               items:
 *                 $ref: '#/components/schemas/Reagent'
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
 *         content:
 *           application/json:
 *             schema:
 *               $ref: '#/components/schemas/Reagent'
 *       404:
 *         description: Reagent not found
 */
router.get("/:id", validateObjectId, getReagentById);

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
 *             $ref: '#/components/schemas/ReagentInput'
 *     responses:
 *       200:
 *         description: Reagent updated
 *         content:
 *           application/json:
 *             schema:
 *               $ref: '#/components/schemas/Reagent'
 *       404:
 *         description: Reagent not found
 */
router.patch("/:id", validateObjectId, updateReagent);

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
router.delete("/:id", validateObjectId, deleteReagent);

/**
 * @swagger
  * /reagent/batch:
 *   post:
 *     summary: Find multiple reagents by their IDs
 *     tags: [Reagents]
 *     requestBody:
 *       required: true
 *       content:
 *         application/json:
 *           schema:
 *             type: object
 *             required:
 *               - ids
 *             properties:
 *               ids:
 *                 type: array
 *                 items:
 *                   type: string
 *                 description: Array of Reagent document IDs
 *                 example:
 *                   - "651234abcd1234abcd5678ef"
 *                   - "651234abcd1234abcd5678f0"
 *     responses:
 *       200:
 *         description: List of reagents
 *         content:
 *           application/json:
 *             schema:
 *               type: array
 *               items:
 *                 $ref: '#/components/schemas/Reagent'
 */
router.post("/batch", getReagentsByIdsController);


export default router;
