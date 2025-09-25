import { Router } from "express";
const router = Router();
import {postReagentData} from '../controller/reagentController.js';

// Post new Reagent data
router.post('/data', postReagentData);

export default router;