import { Router } from "express";
const router = Router();
import {postInstrumentData} from '../controller/instrumentController.js';

// Post new instrument data
router.post('/data', postInstrumentData);

export default router;