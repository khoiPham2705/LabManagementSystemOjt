import MedicalRecord from "../models/MedicalRecord.js";
import Patient from "../models/Patient.js";


// Create 
export const createRecordService = async (data) => {
    const record = new MedicalRecord(data);
    return await record.save();
};

// Get all 
export const getAllRecordsService = async ({ page = 1, limit = 10, patientId, search }, user) => {
    let query = { isDeleted: false };
    if (patientId) query.patientId = patientId;
    if (search) query.clinicalNotes = { $regex: search, $options: "i" };

    const records = await MedicalRecord.find(query)
        .populate("patientId", "fullName dateOfBirth gender")
        .skip((page - 1) * limit)
        .limit(Number(limit))
        .sort({ visitDate: -1 });

    const total = await MedicalRecord.countDocuments(query);

    // Log access
    const userId = user.username || user.id;
    await MedicalRecord.updateMany(
        { _id: { $in: records.map(r => r._id) } },
        { $push: { accessLog: { accessedBy: userId, accessedAt: new Date(), action: "view" } } }
    );

    return { total, page: Number(page), limit: Number(limit), records };
};

// Get record detail for a patient
export const getRecordDetailService = async (patientId, queryParams, user) => {
    const { startDate, endDate, testType, instrument } = queryParams;

    const patient = await Patient.findById(patientId).select(
        "fullName dateOfBirth gender phone email address"
    );

    const record = await MedicalRecord.findOne({
        patientId,
        isDeleted: false,
    });

    if (!record) throw new Error("Medical record not found");

    // Filter test results
    let testResults = record.testResults;
    if (startDate || endDate) {
        const visitDate = new Date(record.visitDate);
        testResults = testResults.filter(
            tr =>
                (!startDate || visitDate >= new Date(startDate)) &&
                (!endDate || visitDate <= new Date(endDate))
        );
    }
    if (testType) testResults = testResults.filter(tr => tr.testName === testType);
    if (instrument) testResults = testResults.filter(tr => tr.instrumentUsed === instrument);

    // Warning if errors exist
    const warning = testResults.some(tr => tr.errorMessage)
        ? "Some test results have errors. Please review carefully."
        : null;

    // Log access
    record.accessLog = record.accessLog || [];
    record.accessLog.push({
        accessedBy: user.username || user.id,
        accessedAt: new Date(),
        action: "viewDetail",
    });
    await record.save();

    return { patient, medicalRecord: { visitDate: record.visitDate, testResults, clinicalNotes: record.clinicalNotes, warning } };
};

// Update record
export const updateRecordService = async (id, data) => {
    const { updatedBy, testResults, clinicalNotes, patientInfo } = data;

    const record = await MedicalRecord.findById(id);
    if (!record || record.isDeleted) throw new Error("Medical record not found");

    // Version history
    record.updateHistory.push({
        updatedBy,
        updatedAt: new Date(),
        changedFields: Object.keys(data),
    });

    // Update patient info
    if (patientInfo) await Patient.findByIdAndUpdate(record.patientId, patientInfo, { new: true });

    if (testResults) record.testResults = testResults;
    if (clinicalNotes) record.clinicalNotes = clinicalNotes;
    record.updatedBy = updatedBy;

    return await record.save();
};

// Soft delete record
export const deleteRecordService = async (id, user) => {
    const record = await MedicalRecord.findById(id);
    if (!record || record.isDeleted) throw new Error("Medical record not found");

    // Check linked test orders
    const linkedOrder = await TestOrder.exists({
        medicalRecordId: id,
        status: { $in: ["Pending", "Ongoing"] },
    });
    if (linkedOrder) throw new Error("Cannot delete: linked test orders exist");

    record.isDeleted = true;
    record.deletedAt = new Date();
    record.deletedBy = user.username || "Unknown";

    return await record.save();
};
