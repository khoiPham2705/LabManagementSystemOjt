import { Router } from "express";
const router = Router();
import {postConfigData} from '../controller/configController.js';

// Post new Config data
router.post('/data', postConfigData);

export default router;