import express from "express";
import * as TestOrderController from "../controllers/TestOrderController.js";

const router = express.Router();

router.post("/", TestOrderController.createTestOrder);

export default router;
