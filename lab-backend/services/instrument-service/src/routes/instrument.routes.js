import { Router } from "express";
import {
  createInstrument,
  getInstruments,
  getInstrumentById,
  changeMode,
  updateInstrument,
  deleteInstrument,
  linkReagentsController,
  linkConfigurationsController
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
 *     responses:
 *       200:
 *         description: Instrument details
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
 *     summary: Update instrument (general fields like name or status)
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
 *               name:
 *                 type: string
 *               status:
 *                 type: string
 *                 enum: [Ready, Maintenance, Inactive]
 *     responses:
 *       200:
 *         description: Instrument updated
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
 */
router.delete("/:id", validateObjectId, deleteInstrument);

/**
 * @swagger
 * /instrument/{id}/reagents/link:
 *   post:
 *     summary: Link reagents from warehouse-service to an instrument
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
 *               reagentIds:
 *                 type: array
 *                 items:
 *                   type: string
 *     responses:
 *       200:
 *         description: Reagents linked successfully
 */
router.post("/:id/reagents/link", validateObjectId, linkReagentsController);

/**
 * @swagger
 * /instrument/{id}/configurations/link:
 *   post:
 *     summary: Link configurations from warehouse-service to an instrument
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
 *               configIds:
 *                 type: array
 *                 items:
 *                   type: string
 *     responses:
 *       200:
 *         description: Configurations linked successfully
 */
router.post("/:id/configurations/link", validateObjectId, linkConfigurationsController);

export default router;
