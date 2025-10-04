/**
 * @swagger
 * components:
 *   schemas:
 *     Reagent:
 *       type: object
 *       properties:
 *         _id:
 *           type: string
 *           example: 651234abcd1234abcd5678ef
 *         name:
 *           type: string
 *           description: Reagent name
 *           example: Blood Glucose Reagent
 *         description:
 *           type: string
 *           description: Short description of the reagent
 *           example: Used for glucose testing
 *         catalogNumber:
 *           type: string
 *           description: Catalog number provided by manufacturer
 *           example: CAT-12345
 *         manufacturer:
 *           type: string
 *           description: Manufacturer's name
 *           example: Roche
 *         lotNumber:
 *           type: string
 *           description: Batch/lot number of reagent
 *           example: LOT-2025-01A
 *         expirationDate:
 *           type: string
 *           format: date
 *           description: Expiration date (YYYY-MM-DD)
 *           example: 2025-12-31
 *         createdAt:
 *           type: string
 *           format: date-time
 *         updatedAt:
 *           type: string
 *           format: date-time
 *
 *     ReagentInput:
 *       type: object
 *       required:
 *         - name
 *         - description
 *         - catalogNumber
 *         - manufacturer
 *         - lotNumber
 *         - expirationDate
 *       properties:
 *         name:
 *           type: string
 *           example: Blood Glucose Reagent
 *         description:
 *           type: string
 *           example: Used for glucose testing
 *         catalogNumber:
 *           type: string
 *           example: CAT-12345
 *         manufacturer:
 *           type: string
 *           example: Roche
 *         lotNumber:
 *           type: string
 *           example: LOT-2025-01A
 *         expirationDate:
 *           type: string
 *           format: date
 *           example: 2025-12-31
 */
