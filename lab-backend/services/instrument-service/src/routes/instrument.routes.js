
import { Router } from "express";
import * as instrumentController from "../controllers/instrumentController.js";

const router = Router();

// Create instrument
router.post("/", instrumentController.createInstrument);

// Get all instruments
router.get("/", instrumentController.getInstruments);



// Change instrument mode
router.patch("/:id/mode", instrumentController.changeMode);

// Update reagents
router.patch("/:id/reagents", instrumentController.updateReagents);

// Update configurations
router.patch("/:id/configurations", instrumentController.updateConfigurations);

// Delete instrument
router.delete("/:id", instrumentController.deleteInstrument);

export default router;
