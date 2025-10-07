import { Router } from "express";
import { postLogin, postLogout, getMe, postCreateUser, getAllUser, postForgetPassword, postVerifyOTP, getUserById, putUpdateUser, putChangePassword } from "../controllers/auth.controller.js";
import requireAuth from '../middlewares/requireAuth.js'
import { requirePrivilege } from "../middlewares/requirePrivilege.js";
const router = Router();

/**
 * @swagger
 * components:
 *   securitySchemes:
 *     cookieAuth:
 *       type: apiKey
 *       in: cookie
 *       name: token

 *
 *   schemas:
 *     User:
 *       type: object
 *       properties:
 *         _id:
 *           type: string
 *           example: "66f1f2e0c8f0a1b2c3d4e5f6"
 *         fullName:
 *           type: string
 *           example: "Tran Minh Thong"
 *         email:
 *           type: string
 *           format: email
 *           example: "thong@example.com"
 *         identifyNumber:
 *           type: string
 *           example: "0123456789"
 *         phoneNumber:
 *           type: string
 *           example: "0983123456"
 *         gender:
 *           type: string
 *           enum: [MALE, FEMALE]
 *           example: "MALE"
 *         role:
 *           type: object
 *           properties:
 *             _id:
 *               type: string
 *               example: "66f1f2e0c8f0a1b2c3d4e5f7"
 *             roleName:
 *               type: string
 *               example: "Admin"
 *             roleCode:
 *               type: string
 *               example: "ADMIN"
 *         dateOfBirth:
 *           type: string
 *           format: date
 *           example: "1999-05-01"
 *         address:
 *           type: string
 *           example: "Thu Duc, HCM"
 *         isActive:
 *           type: boolean
 *           example: true
 *         isLocked:
 *           type: boolean
 *           example: false
 *         createdAt:
 *           type: string
 *           format: date-time
 *           example: "2025-10-07T10:00:00.000Z"
 *         updatedAt:
 *           type: string
 *           format: date-time
 *           example: "2025-10-07T10:30:00.000Z"
 *       required:
 *         - fullName
 *         - email
 *         - role
 *         - phoneNumber
 *         - identifyNumber
 *         - address
 *         - dateOfBirth
 *         - gender
 *
 *     UpdateUserRequest:
 *       type: object
 *       properties:
 *         fullName:
 *           type: string
 *         email:
 *           type: string
 *         phoneNumber:
 *           type: string
 *         gender:
 *           type: string
 *           enum: [MALE, FEMALE]
 *         dateOfBirth:
 *           type: string
 *           format: date
 *         address:
 *           type: string
 *
 *     ErrorResponse:
 *       type: object
 *       properties:
 *         message:
 *           type: string
 *           example: "Validation failed"
 *         error:
 *           type: object
 *           additionalProperties:
 *             type: string
 *           example:
 *             email: "Email is invalid"
 *             role: "Invalid role"
 */

/**
 * @swagger
 * /auth/login:
 *   post:
 *     tags: [Auth]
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
 *     tags: [Auth]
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

/**
 * @swagger
 * /auth/logout:
 *   post:
 *     tags: [Auth]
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

/**
 * @swagger
 * /auth/change-password:
 *   put:
 *     tags: [Auth]
 *     summary: Change user password
 *     description: Requires old password, new password, and confirm password.
 *     security:
 *       - bearerAuth: []
 *     requestBody:
 *       required: true
 *       content:
 *         application/json:
 *           schema:
 *             type: object
 *             required:
 *               - oldPassword
 *               - newPassword
 *               - confirmPassword
 *             properties:
 *               oldPassword:
 *                 type: string
 *                 example: OldPass123!
 *               newPassword:
 *                 type: string
 *                 example: NewPass456!
 *               confirmPassword:
 *                 type: string
 *                 example: NewPass456!
 *     responses:
 *       200:
 *         description: Password updated successfully
 *         content:
 *           application/json:
 *             schema:
 *               type: object
 *               properties:
 *                 message:
 *                   type: string
 *                   example: Password updated successfully
 *       400:
 *         description: Validation errors
 *       401:
 *         description: Unauthorized
 *       403:
 *         description: Forbidden
 */
router.put("/change-password", requireAuth, putChangePassword);

router.post("/forget-password", postForgetPassword);
router.post("/verify-otp", postVerifyOTP);

/**
 * @swagger
 * /auth/create-user:
 *   post:
 *     tags: [CRUD]
 *     summary: Create a new user
 *     description: Requires privilege `user.create`.
 *     security:
 *       - bearerAuth: []
 *     requestBody:
 *       required: true
 *       content:
 *         application/json:
 *           schema:
 *             type: object
 *             required:
 *               - fullName
 *               - email
 *               - password
 *               - role
 *               - dateOfBirth
 *               - address
 *               - identifyNumber
 *               - phoneNumber
 *             properties:
 *               fullName:
 *                 type: string
 *               email:
 *                 type: string
 *                 format: email
 *               password:
 *                 type: string
 *                 example: "P@ssw0rd!"
 *               identifyNumber:
 *                 type: string
 *                 example: "0123456789"
 *               gender:
 *                 type: string
 *                 enum: [MALE, FEMALE]
 *               phoneNumber:
 *                 type: string
 *               role:
 *                 type: string
 *                 description: Role ID (Mongo ObjectId)
 *               dateOfBirth:
 *                 type: string
 *                 format: date
 *               address:
 *                 type: string
 *     responses:
 *       200:
 *         description: User created successfully
 *       400:
 *         description: Validation failed
 *       401:
 *         description: Unauthorized
 *       403:
 *         description: Forbidden
 *       409:
 *         description: Conflict (duplicate keys)
 */
router.post("/create-user", requireAuth, requirePrivilege("user.create"), postCreateUser);

/**
 * @swagger
 * /auth/update-user/{id}:
 *   put:
 *     tags: [CRUD]
 *     summary: Update user
 *     description: Requires privilege `user.modify`.
 *     security:
 *       - cookieAuth: []
 *     parameters:
 *       - name: id
 *         in: path
 *         required: true
 *         schema:
 *           type: string
 *     requestBody:
 *       content:
 *         application/json:
 *           schema:
 *             $ref: '#/components/schemas/UpdateUserRequest'
 *     responses:
 *       200:
 *         description: Updated successfully
 *       400:
 *         description: Validation failed
 *       404:
 *         description: User not found
 *       409:
 *         description: Conflict
 */
router.put("/update-user/:id", putUpdateUser);

/**
 * @swagger
 * /auth/getUserById/{id}:
 *   get:
 *     tags: [CRUD]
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
 *       400:
 *         description: Invalid ID format
 *       404:
 *         description: User not found
 *       401:
 *         description: Unauthorized
 *       403:
 *         description: Account disabled
 */
router.get("/getUserById/:id", requireAuth, requirePrivilege("user.view"), getUserById);

router.get("/getAllUser", requireAuth, requirePrivilege("user.view"), getAllUser);

export default router;
