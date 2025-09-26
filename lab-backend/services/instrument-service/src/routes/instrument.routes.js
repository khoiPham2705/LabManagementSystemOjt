import { Router } from "express";
import {
  createInstrument,
  getInstruments,
  getInstrumentById,
  changeMode,
  updateReagents,
  updateConfigurations,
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
 *             type: object
 *             properties:
 *               name:
 *                 type: string
 *               status:
 *                 type: string
 *     responses:
 *       201:
 *         description: Instrument created successfully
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
 */
router.get("/", getInstruments);

/**
 * @swagger
 * /instrument/{id}:
 *   get:
 *     summary: Get instrument by ID
 *     tags: [Instruments]
 *     parameters:
 *       - in: path
 *         name: id
 *         required: true
 *         schema:
 *           type: string
 *           example: 652fcab12e8e7a9f2c9d334b
 *     responses:
 *       200:
 *         description: Instrument details
 *       400:
 *         description: Invalid ID format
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
 * /instrument/{id}/reagents:
 *   patch:
 *     summary: Update instrument reagents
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
 *               reagents:
 *                 type: array
 *                 items:
 *                   type: string
 *     responses:
 *       200:
 *         description: Reagents updated successfully
 */
router.patch("/:id/reagents", validateObjectId, updateReagents);

/**
 * @swagger
 * /instrument/{id}/configurations:
 *   patch:
 *     summary: Update instrument configurations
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
 *               configurations:
 *                 type: object
 *     responses:
 *       200:
 *         description: Configurations updated successfully
 */
router.patch("/:id/configurations", validateObjectId, updateConfigurations);

/**
 * @swagger
 * /instrument/test:
 *   get:
 *     summary: Test Swagger
 *     tags: [Instruments]
 *     responses:
 *       200:
 *         description: Swagger is working
 */
router.get("/test", (req, res) => res.json({ message: "swagger works!" }));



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
 *       400:
 *         description: Invalid ID format
 *       404:
 *         description: Instrument not found
 */
router.delete("/:id", validateObjectId, deleteInstrument);

export default router;
