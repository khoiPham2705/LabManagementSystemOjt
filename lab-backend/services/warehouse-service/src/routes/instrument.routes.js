import { Router } from "express";
import {
  createInstrument,
  getInstruments,
  getInstrumentById,
  changeMode,
  updateInstrument,
  deleteInstrument,
} from "../controllers/instrumentController.js";
import mongoose from "mongoose";

const router = Router();

/**
 * Middleware to validate Mongo ObjectId
 */
const validateObjectId = (req, res, next) => {
  if (!mongoose.Types.ObjectId.isValid(req.params.id)) {
    return res.status(400).json({ message: "Invalid ID format" });
  }
  next();
};

/**
 * @swagger
 * tags:
 *   name: Instruments
 *   description: Instrument management
 */



/**
 * @swagger
 * /instrument:
 *   post:
 *     summary: Create a new instrument
 *     tags: [Instruments]
 *     requestBody:
 *       required: true
 *       content:
 *         application/json:
 *           schema:
 *             $ref: '#/components/schemas/InstrumentInput'
 *     responses:
 *       201:
 *         description: Instrument created
 *         content:
 *           application/json:
 *             schema:
 *               $ref: '#/components/schemas/Instrument'
 */
router.post("/", createInstrument);

/**
 * @swagger
 * /instrument:
 *   get:
 *     summary: Get all instruments
 *     tags: [Instruments]
 *     responses:
 *       200:
 *         description: List of instruments
 *         content:
 *           application/json:
 *             schema:
 *               type: array
 *               items:
 *                 $ref: '#/components/schemas/Instrument'
 */
router.get("/", getInstruments);

/**
 * @swagger
 * /instrument/{id}:
 *   get:
 *     summary: Get an instrument by ID
 *     tags: [Instruments]
 *     parameters:
 *       - in: path
 *         name: id
 *         required: true
 *         schema:
 *           type: string
 *     responses:
 *       200:
 *         description: Instrument details
 *         content:
 *           application/json:
 *             schema:
 *               $ref: '#/components/schemas/Instrument'
 *       404:
 *         description: Instrument not found
 */
router.get("/:id", validateObjectId, getInstrumentById);

/**
 * @swagger
 * /instrument/{id}/mode:
 *   patch:
 *     summary: Change instrument mode
 *     tags: [Instruments]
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
 *               mode:
 *                 type: string
 *               reason:
 *                 type: string
 *               userId:
 *                 type: string
 *     responses:
 *       200:
 *         description: Mode updated successfully
 */
router.patch("/:id/mode", validateObjectId, changeMode);

/**
 * @swagger
 * /instrument/{id}:
 *   patch:
 *     summary: Update an instrument
 *     tags: [Instruments]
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
 *             $ref: '#/components/schemas/InstrumentInput'
 *     responses:
 *       200:
 *         description: Instrument updated
 *         content:
 *           application/json:
 *             schema:
 *               $ref: '#/components/schemas/Instrument'
 *       404:
 *         description: Instrument not found
 */
router.patch("/:id", validateObjectId, updateInstrument);

/**
 * @swagger
 * /instrument/{id}:
 *   delete:
 *     summary: Delete an instrument
 *     tags: [Instruments]
 *     parameters:
 *       - in: path
 *         name: id
 *         required: true
 *         schema:
 *           type: string
 *     responses:
 *       200:
 *         description: Instrument deleted
 *       404:
 *         description: Instrument not found
 */
router.delete("/:id", validateObjectId, deleteInstrument);




export default router;
