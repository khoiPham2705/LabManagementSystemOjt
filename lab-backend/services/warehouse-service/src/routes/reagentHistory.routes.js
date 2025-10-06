import {Router} from "express";
import { createReagentSupply } from "../controllers/reagentSupplyController.js";
import { createReagentUsage } from "../controllers/reagentUsageController.js";

const router = Router();

/**
 * @swagger
 * /api/reagents/history/supply:
 *   post:
 *     summary: Log a new reagent supply
 *     tags: [ReagentHistory]
 *     requestBody:
 *       required: true
 *       content:
 *         application/json:
 *           schema:
 *             $ref: '#/components/schemas/ReagentSupplyInput'
 *     responses:
 *       201:
 *         description: Created
 *         content:
 *           application/json:
 *             schema:
 *               $ref: '#/components/schemas/ReagentSupplyHistory'
 */
router.post("/supply", createReagentSupply);

/**
 * @swagger
 * /api/reagents/history/usage:
 *   post:
 *     summary: Log reagent usage
 *     tags: [ReagentHistory]
 *     requestBody:
 *       required: true
 *       content:
 *         application/json:
 *           schema:
 *             $ref: '#/components/schemas/ReagentUsageInput'
 *     responses:
 *       201:
 *         description: Created
 *         content:
 *           application/json:
 *             schema:
 *               $ref: '#/components/schemas/ReagentUsageHistory'
 */
router.post("/usage", createReagentUsage);

export default router;
