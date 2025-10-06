import { Router } from "express";
import mongoose from "mongoose";
import {
  createConfig,
  getConfigs,
  getConfigById,
  updateConfig,
  deleteConfig,
  getConfigsByIdsController
} from "../controllers/configController.js";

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
 *   name: Configs
 *   description: Configuration management
 */

/**
 * @swagger
 * /config:
 *   post:
 *     summary: Create a new config
 *     tags: [Configs]
 *     requestBody:
 *       required: true
 *       content:
 *         application/json:
 *           schema:
 *             $ref: '#/components/schemas/ConfigInput'
 *     responses:
 *       201:
 *         description: Config created
 *         content:
 *           application/json:
 *             schema:
 *               $ref: '#/components/schemas/Config'
 */
router.post("/", createConfig);

/**
 * @swagger
 * /config:
 *   get:
 *     summary: Get all configs
 *     tags: [Configs]
 *     responses:
 *       200:
 *         description: List of configs
 *         content:
 *           application/json:
 *             schema:
 *               type: array
 *               items:
 *                 $ref: '#/components/schemas/Config'
 */
router.get("/", getConfigs);

/**
 * @swagger
 * /config/{id}:
 *   get:
 *     summary: Get a config by ID
 *     tags: [Configs]
 *     parameters:
 *       - in: path
 *         name: id
 *         required: true
 *         schema:
 *           type: string
 *     responses:
 *       200:
 *         description: Config details
 *         content:
 *           application/json:
 *             schema:
 *               $ref: '#/components/schemas/Config'
 *       404:
 *         description: Config not found
 */
router.get("/:id", validateObjectId, getConfigById);

/**
 * @swagger
 * /config/{id}:
 *   patch:
 *     summary: Update a config
 *     tags: [Configs]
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
 *             $ref: '#/components/schemas/ConfigInput'
 *     responses:
 *       200:
 *         description: Config updated
 *         content:
 *           application/json:
 *             schema:
 *               $ref: '#/components/schemas/Config'
 *       404:
 *         description: Config not found
 */
router.patch("/:id", validateObjectId, updateConfig);

/**
 * @swagger
 * /config/{id}:
 *   delete:
 *     summary: Delete a config
 *     tags: [Configs]
 *     parameters:
 *       - in: path
 *         name: id
 *         required: true
 *         schema:
 *           type: string
 *     responses:
 *       200:
 *         description: Config deleted
 *       404:
 *         description: Config not found
 */
router.delete("/:id", validateObjectId, deleteConfig);

/**
 * @swagger
 * /config/byIds:
 *   post:
 *     summary: Find multiple configurations by their IDs
 *     tags: [Configs]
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
 *                 description: Array of Configuration IDs
 *                 example:
 *                   - "651234abcd1234abcd5678ef"
 *                   - "651234abcd1234abcd5678f0"
 *     responses:
 *       200:
 *         description: List of found configurations
 *         content:
 *           application/json:
 *             schema:
 *               type: array
 *               items:
 *                 $ref: '#/components/schemas/Config'
 *       400:
 *         description: Invalid ID format or one or more IDs do not exist.
 */
router.post("/byIds", getConfigsByIdsController);

export default router;