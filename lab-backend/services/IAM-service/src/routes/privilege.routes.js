import { Router } from "express";
import { getAllPrivileges, getPrivilegeById } from "../controllers/privilege.controller.js";
const router = Router();

router.get("/", getAllPrivileges);
router.get("/:id", getPrivilegeById);

export default router;