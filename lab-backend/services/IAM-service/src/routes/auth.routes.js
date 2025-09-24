import { Router } from "express";
import { postLogin, postLogout, getMe } from "../controllers/auth.controller.js";
import {requireAuth} from "../middlewares/requireAuth.js";

const router = Router();
router.post("/login", postLogin);
router.get("/me", requireAuth, getMe);
router.post("/logout", requireAuth, postLogout);

export default router;