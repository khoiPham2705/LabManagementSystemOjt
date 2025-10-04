/**
 * @swagger
 * components:
 *   schemas:
 *     Instrument:
 *       type: object
 *       properties:
 *         _id:
 *           type: string
 *           example: 651234abcd1234abcd5678ef
 *         name:
 *           type: string
 *           description: Instrument's name
 *           example: Hematology Analyzer X200
 *         status:
 *           type: string
 *           enum: [Ready, Maintenance, Inactive]
 *           description: Instrument's status
 *           example: Ready
 *         reagentIds:
 *           type: array
 *           items:
 *             type: string
 *           example: "651234abcd1234abcd5678ef"
 *         configurations:
 *           type: array
 *           items:
 *             $ref: '#/components/schemas/Config'
 *         lastModeChange:
 *           type: object
 *           properties:
 *             previous:
 *               type: string
 *               example: Maintenance
 *             new:
 *               type: string
 *               example: Ready
 *             reason:
 *               type: string
 *               example: Initial creation
 *             time:
 *               type: string
 *               format: date-time
 *               example: 2025-10-02T10:15:30Z
 *         createdAt:
 *           type: string
 *           format: date-time
 *         updatedAt:
 *           type: string
 *           format: date-time
 *
 *     InstrumentInput:
 *       type: object
 *       required:
 *         - name
 *       properties:
 *         name:
 *           type: string
 *           example: Hematology Analyzer X200
 *         status:
 *           type: string
 *           enum: [Ready, Maintenance, Inactive]
 *           example: Ready
 *         reagentIds:
 *           type: array
 *           items:
 *             type: string
 *           example: ["651234abcd1234abcd5678ef"]
 *         configIds:
 *           type: array
 *           items:
 *             type: string
 *           example: ["651234abcd1234abcd5678ef"]
 *
 *     Config:
 *       type: object
 *       properties:
 *         _id:
 *           type: string
 *           example: "651234abcd1234abcd5678ef"
 *         name:
 *           type: string
 *           description: Config's name
 *           example: Default Config
 *         description:
 *           type: string
 *           description: Short description for config
 *           example: Minimum reagent volume for operation
 *         createdAt:
 *           type: string
 *           format: date-time
 *         updatedAt:
 *           type: string
 *           format: date-time
 *
 *     ConfigInput:
 *       type: object
 *       required:
 *         - name
 *         - description 
 *       properties:
 *         name:
 *           type: string
 *           example: Default Config
 *         description:
 *           type: string
 *           example: Minimum reagent volume for operation
 */