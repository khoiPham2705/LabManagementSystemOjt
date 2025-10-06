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


//swagger cho logout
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
 *     description: Requires the old password, new password, and confirm password. The new password must be different from the old one.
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
 *                 description: Current password
 *                 example: OldPass123!
 *               newPassword:
 *                 type: string
 *                 description: New password (must be different from old)
 *                 example: NewPass456!
 *               confirmPassword:
 *                 type: string
 *                 description: Must match newPassword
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
 *         content:
 *           application/json:
 *             schema:
 *               type: object
 *               properties:
 *                 message:
 *                   type: string
 *                   example: Validation failed
 *                 error:
 *                   type: object
 *                   additionalProperties:
 *                     type: string
 *                   example:
 *                     oldPassword: "Old password is incorrect"
 *                     newPassword: "New password must be different from old password"
 *       401:
 *         description: Unauthorized (no valid token provided)
 *       403:
 *         description: Forbidden (user not allowed to change password)
 */

router.put("/change-password", requireAuth, putChangePassword);

router.post("/forget-password",  postForgetPassword);
router.post("/verify-otp", postVerifyOTP);

// CRUD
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
 *                 example: "Tran Minh Thong"
 *               email:
 *                 type: string
 *                 format: email
 *                 example: "thong@example.com"
 *               password:
 *                 type: string
 *                 minLength: 6
 *                 example: "P@ssw0rd!"
 *               identifyNumber:
 *                 type: string
 *                 description: "9–12 digits"
 *                 example: "0123456789"
 *               gender:
 *                 type: string
 *                 enum: [MALE, FEMALE]
 *               phoneNumber:
 *                 type: string
 *                 example: "0983123456"
 *               role:
 *                 type: string
 *                 description: "Role ID (Mongo ObjectId)"
 *                 example: "66f1f2e0c8f0a1b2c3d4e5f6"
 *               dateOfBirth:
 *                 type: string
 *                 format: date
 *                 example: "1999-05-01"
 *               address:
 *                 type: string
 *                 maxLength: 200
 *                 example: "Thu Duc, HCM"
 *     responses:
 *       '200':
 *         description: User created successfully 
 *         content:
 *           application/json:
 *             schema:
 *               type: object
 *               properties:
 *                 message:
 *                   type: string
 *                   example: "User created successfully"
 *       '400':
 *         description: Validation failed
 *         content:
 *           application/json:
 *             schema:
 *               type: object
 *               properties:
 *                 message:
 *                   type: string
 *                   example: "Validation failed"
 *                 error:
 *                   type: object
 *                   additionalProperties:
 *                     type: string
 *                   example:
 *                     email: "Email is invalid"
 *                     password: "Password is required"
 *                     role: "Invalid role"
 *       '401':
 *         description: Unauthorized
 *       '403':
 *         description: Forbidden (missing privileges)
 *       '409':
 *         description: Conflict (duplicate keys)
 *         content:
 *           application/json:
 *             schema:
 *               type: object
 *               properties:
 *                 message:
 *                   type: string
 *                   example: "Conflict"
 *                 error:
 *                   type: object
 *                   additionalProperties:
 *                     type: string
 *                   example:
 *                     email: "email is already in use"
 */
router.post("/create-user", requireAuth, requirePrivilege("user.create"), postCreateUser);

/**
 * @swagger
 * /auth/update-user/{id}:
 *   put:
 *     tags: [CRUD]
 *     summary: Update a user's profile
 *     description: Requires privilege `user.modify`.
 *     security:
 *       - cookieAuth: []       
 *     parameters:
 *       - name: id
 *         in: path
 *         required: true
 *         description: MongoDB ObjectId of the user
 *         schema:
 *           type: string
 *           pattern: "^[a-fA-F0-9]{24}$"
 *     requestBody:
 *       required: true
 *       content:
 *         application/json:
 *           schema:
 *             $ref: '#/components/schemas/UpdateUserRequest'
 *           examples:
 *             valid:
 *               summary: Valid update
 *               value:
 *                 email: "newmail@example.com"
 *                 fullName: "Nguyen Van A"
 *                 dateOfBirth: "2003-01-01"
 *                 gender: "FEMALE"
 *                 phoneNumber: "0123456789"
 *                 address: "123 Nguyen Thai Son, Go Vap, HCM"
 *             invalidDate:
 *               summary: Invalid date format
 *               value:
 *                 dateOfBirth: "2003-1a"
 *     responses:
 *       200:
 *         description: Updated successfully
 *         content:
 *           application/json:
 *             schema:
 *               type: object
 *               properties:
 *                 message:
 *                   type: string
 *                   example: "User updated successfully"
 *       400:
 *         description: Validation failed (DOB format/manual + Mongoose schema)
 *         content:
 *           application/json:
 *             schema:
 *               $ref: '#/components/schemas/ErrorResponse'
 *             examples:
 *               invalidDOBFormat:
 *                 value:
 *                   message: "Validation failed"
 *                   error:
 *                     dateOfBirth: "dateOfBirth must be in YYYY-MM-DD format"
 *       401:
 *         description: Unauthorized (missing/invalid cookie)
 *       403:
 *         description: Forbidden (missing privileges or account disabled/locked)
 *       404:
 *         description: User not found
 *       409:
 *         description: Conflict (duplicate keys)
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