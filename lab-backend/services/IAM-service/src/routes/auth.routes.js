import { Router } from "express";
import { postLogin, postLogout, getMe, postCreateUser, getAllUser, postForgetPassword, postVerifyOTP, getUserById } from "../controllers/auth.controller.js";
import requireAuth from '../middlewares/requireAuth.js'
import { requirePrivilege } from "../middlewares/requirePrivilege.js";
const router = Router();

/**
 * @swagger
 * /auth/login:
 *   post:
 *     summary: Login user
 *     requestBody:
 *       required: true
 *       content:
 *         application/json:
 *           schema:
 *             type: object
 *             properties:
 *               email:
 *                 type: string
 *                 format: email
 *               password:
 *                 type: string
 *               remember:
 *                 type: boolean
 *     responses:
 *       200:
 *         description: Successful login
 *         content:
 *           application/json:
 *             schema:
 *               type: object
 *               properties:
 *                 user:
 *                   $ref: '#/components/schemas/User'
 *                 isPasswordExpired:
 *                   type: boolean
 *       401:
 *         description: Invalid/Missing email or password
 *       403:
 *         description: Account is locked
 */
router.post("/login", postLogin);


/**
 * @swagger
 * /auth/me:
 *   get:
 *     summary: Get current logged-in user
 *     security:
 *       - bearerAuth: []
 *     responses:
 *       200:
 *         description: Current user info
 *         content:
 *           application/json:
 *             schema:
 *               type: object
 *               properties:
 *                 user:
 *                   $ref: '#/components/schemas/User'
 *       401:
 *         description: Unauthorized
 *       403:
 *         description: Account disabled
 */
router.get("/me", requireAuth, getMe);


//swagger cho logout
/**
 * @swagger
 * /auth/logout:
 *   post:
 *     summary: Logout user
 *     security:
 *       - bearerAuth: []
 *     responses:
 *       200:
 *         description: Successful logout
 *         content:
 *           application/json:
 *             schema:
 *               type: object
 *               properties:
 *                 message:
 *                   type: string
 *                   example: Logged out
 *       401:
 *         description: Unauthorized
 *       403:
 *         description: Account disabled
 */
router.post("/logout", requireAuth, postLogout);
router.post("/forget-password",  postForgetPassword);
router.post("/verify-otp", postVerifyOTP);

// CRUD
router.post("/create-user", postCreateUser);

/**
 * @swagger
 * /auth/getUserById/{id}:
 *   get:
 *     summary: Get user by ID
 *     security:
 *       - bearerAuth: []
 *     parameters:
 *       - in: path
 *         name: id
 *         required: true
 *         description: User ID
 *         schema:
 *           type: string
 *     responses:
 *       200:
 *         description: User found
 *         content:
 *           application/json:
 *             schema:
 *               type: object
 *               properties:
 *                 user:
 *                   $ref: '#/components/schemas/User'
 *       404:
 *         description: User not found
 *       401:
 *         description: Unauthorized
 *       403:
 *         description: Account disabled
 */
router.get("/getUserById/:id", requireAuth, requirePrivilege('user.view'), getUserById);


router.get("/getAllUser", requireAuth, requirePrivilege('user.view'), getAllUser); //EXAMPLE: http://localhost:5000/api/auth/getAllUser?page=1&limit=10&q=thong&roleCode=ADMIN&gender=MALE&isActive=true&sort=createdAt:desc

export default router;