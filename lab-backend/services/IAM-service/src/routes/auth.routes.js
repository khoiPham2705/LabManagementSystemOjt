import { Router } from "express";
import { postLogin, postLogout, getMe, postCreateUser, getAllUser, postForgetPassword, postVerifyOTP } from "../controllers/auth.controller.js";
import requireAuth from '../middlewares/requireAuth.js'
import { requirePrivilege } from "../middlewares/requirePrivilege.js";

const router = Router();
router.post("/login", postLogin);
router.get("/me", requireAuth, getMe);
router.post("/logout", requireAuth, postLogout);
router.post("/forget-password",  postForgetPassword);
router.post("/verify-otp", postVerifyOTP);

// CRUD
// router.post("/create-user", postCreateUser);
// router.get("/getAllUser", requireAuth, requirePrivilege('user.view'), getAllUser); //EXAMPLE: http://localhost:5000/api/auth/getAllUser?page=1&limit=10&q=thong&roleCode=ADMIN&gender=MALE&isActive=true&sort=createdAt:desc

export default router;