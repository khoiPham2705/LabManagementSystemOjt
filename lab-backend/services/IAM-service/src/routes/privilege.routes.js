import { Router } from "express";
import { getAllPrivileges, getPrivilegeById } from "../controllers/privilege.controller.js";
import requireAuth from "../middlewares/requireAuth.js";
import { requirePrivilege } from "../middlewares/requirePrivilege.js";
import Role from "../models/Role.js";
const router = Router();

router.get("/", requireAuth, requirePrivilege("role.read"), getAllPrivileges);
router.get("/:id", requireAuth, requirePrivilege("role.read"), getPrivilegeById);

export default router;