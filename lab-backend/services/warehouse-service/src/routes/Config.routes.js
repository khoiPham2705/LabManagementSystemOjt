import { Router } from "express";
import {
  createConfig,
  getConfigs,
  getConfigById,
  updateConfig,
  deleteConfig,
   getConfigsByIdsController
} from "../controllers/configController.js";

const router = Router();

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
router.get("/:id", getConfigById);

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
router.patch("/:id", updateConfig);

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
router.delete("/:id", deleteConfig);


router.post("/byIds", getConfigsByIdsController);

export default router;
