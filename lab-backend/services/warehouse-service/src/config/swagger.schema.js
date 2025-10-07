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
 *           example: ["651234abcd1234abcd5678ef", "651234abcd1234abcd5678ef"]
 *         configIds:
 *           type: array
 *           items:
 *             type: string
 *           example: ["651234abcd1234abcd5678ef", "651234abcd1234abcd5678ef"]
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
 * 
 * 
 *     ReagentSupplyHistory:
 *       type: object
 *       properties:
 *         _id:
 *           type: string
 *           example: "671234abcd1234abcd5678ef"
 *         reagentId:
 *           type: string
 *           description: ID of the reagent (from Instrument Service)
 *           example: "66f8a94ac97e8e12a4b8a1f0"
 *         instrumentId:
 *           type: string
 *           description: Reference to the instrument in warehouse service
 *           example: "651234abcd1234abcd5678ef"
 *         reagentInfo:
 *           type: object
 *           properties:
 *             name:
 *               type: string
 *               example: "Diluent Solution A"
 *             catalogNumber:
 *               type: string
 *               example: "DIL-200"
 *             manufacturer:
 *               type: string
 *               example: "Sysmex"
 *             casNumber:
 *               type: string
 *               example: "7732-18-5"
 *         vendor:
 *           type: object
 *           properties:
 *             vendorId:
 *               type: string
 *               example: "6729b83de12df09d15d3413a"
 *             name:
 *               type: string
 *               example: "BioTech Supplier Co."
 *         supplyOrder:
 *           type: object
 *           properties:
 *             poNumber:
 *               type: string
 *               example: "PO-2025-001"
 *             orderDate:
 *               type: string
 *               format: date
 *               example: "2025-10-06"
 *             receiptDate:
 *               type: string
 *               format: date
 *               example: "2025-10-07"
 *             quantityReceived:
 *               type: number
 *               example: 50
 *             unitOfMeasure:
 *               type: string
 *               example: "bottle"
 *         batchInfo:
 *           type: object
 *           properties:
 *             lotNumber:
 *               type: string
 *               example: "LT-12345"
 *             expirationDate:
 *               type: string
 *               format: date
 *               example: "2026-10-07"
 *         receiving:
 *           type: object
 *           properties:
 *             receivedBy:
 *               type: string
 *               example: "6711aa3e9d7bcd87f44c0e9a"
 *             storageLocation:
 *               type: string
 *               example: "Cold Room A"
 *             receivedAt:
 *               type: string
 *               format: date-time
 *               example: "2025-10-06T09:15:30Z"
 *         status:
 *           type: string
 *           enum: [Received, Partial Shipment, Returned]
 *           example: "Received"
 *         createdAt:
 *           type: string
 *           format: date-time
 *           example: "2025-10-06T09:15:30Z"
 *         updatedAt:
 *           type: string
 *           format: date-time
 *           example: "2025-10-06T09:15:30Z"
 *
 *     ReagentSupplyInput:
 *       type: object
 *       required:
 *         - reagentId
 *         - vendorName
 *         - poNumber
 *         - orderDate
 *         - receiptDate
 *         - quantityReceived
 *         - unitOfMeasure
 *         - lotNumber
 *         - expirationDate
 *         - receivedBy
 *       properties:
 *         reagentId:
 *           type: string
 *           description: Reagent ID from Instrument Service
 *           example: "66f8a94ac97e8e12a4b8a1f0"
 *         instrumentId:
 *           type: string
 *           example: "651234abcd1234abcd5678ef"
 *         vendorId:
 *           type: string
 *           example: "6729b83de12df09d15d3413a"
 *         vendorName:
 *           type: string
 *           example: "BioTech Supplier Co."
 *         poNumber:
 *           type: string
 *           example: "PO-2025-001"
 *         orderDate:
 *           type: string
 *           format: date
 *           example: "2025-10-06"
 *         receiptDate:
 *           type: string
 *           format: date
 *           example: "2025-10-07"
 *         quantityReceived:
 *           type: number
 *           example: 20
 *         unitOfMeasure:
 *           type: string
 *           example: "bottle"
 *         lotNumber:
 *           type: string
 *           example: "LT-12345"
 *         expirationDate:
 *           type: string
 *           format: date
 *           example: "2026-10-06"
 *         receivedBy:
 *           type: string
 *           example: "6711aa3e9d7bcd87f44c0e9a"
 *         storageLocation:
 *           type: string
 *           example: "Cold Room A"
 *
 *     ReagentUsageHistory:
 *       type: object
 *       properties:
 *         _id:
 *           type: string
 *           example: "671234abcd1234abcd5678ef"
 *         reagentId:
 *           type: string
 *           example: "66f8a94ac97e8e12a4b8a1f0"
 *         instrumentId:
 *           type: string
 *           example: "651234abcd1234abcd5678ef"
 *         reagentInfo:
 *           type: object
 *           properties:
 *             name:
 *               type: string
 *               example: "Diluent Solution A"
 *             catalogNumber:
 *               type: string
 *               example: "DIL-200"
 *             manufacturer:
 *               type: string
 *               example: "Sysmex"
 *         action:
 *           type: string
 *           enum: [Used, Discarded, Transferred]
 *           example: "Used"
 *         quantityUsed:
 *           type: number
 *           example: 5
 *         unitOfMeasure:
 *           type: string
 *           example: "mL"
 *         performedBy:
 *           type: string
 *           example: "6711aa3e9d7bcd87f44c0e9a"
 *         timestamp:
 *           type: string
 *           format: date-time
 *           example: "2025-10-06T10:45:00Z"
 *         createdAt:
 *           type: string
 *           format: date-time
 *           example: "2025-10-06T10:45:00Z"
 *         updatedAt:
 *           type: string
 *           format: date-time
 *           example: "2025-10-06T10:45:00Z"
 *
 *     ReagentUsageInput:
 *       type: object
 *       required:
 *         - reagentId
 *         - action
 *         - quantityUsed
 *         - unitOfMeasure
 *         - performedBy
 *       properties:
 *         reagentId:
 *           type: string
 *           example: "66f8a94ac97e8e12a4b8a1f0"
 *         instrumentId:
 *           type: string
 *           example: "651234abcd1234abcd5678ef"
 *         action:
 *           type: string
 *           enum: [Used, Discarded, Transferred]
 *           example: "Used"
 *         quantityUsed:
 *           type: number
 *           example: 5
 *         unitOfMeasure:
 *           type: string
 *           example: "mL"
 *         performedBy:
 *           type: string
 *           example: "6711aa3e9d7bcd87f44c0e9a"
 */