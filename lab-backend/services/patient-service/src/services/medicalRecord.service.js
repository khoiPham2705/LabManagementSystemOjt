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
    if (search) query.diagnosis = { $regex: search, $options: "i" };

    const records = await MedicalRecord.find(query)
        .populate("patientId", "fullName dateOfBirth gender")
        .skip((page - 1) * limit)
        .limit(Number(limit))
        .sort({ visitDate: -1 });

    const total = await MedicalRecord.countDocuments(query);

    // Log access
    const userId = user?.username || user?.id || "anonymous";
    await MedicalRecord.updateMany(
        { _id: { $in: records.map(r => r._id) } },
        { $push: { accessLog: { accessedBy: userId, accessedAt: new Date(), action: "view" } } }
    );

    return { total, page: Number(page), limit: Number(limit), records };
};

// Get record detail for a patient
export const getRecordDetailService = async (patientId, queryParams, user) => {
    const { startDate, endDate, testType, instrument } = queryParams;

    // Patient info
    const patient = await Patient.findById(patientId).select(
        "fullName dateOfBirth gender phone email address"
    );
    if (!patient) throw new Error("Patient not found");

    // Get all records for this patient
    let records = await MedicalRecord.find({ patientId, isDeleted: false })
        .sort({ visitDate: -1 });

    if (!records || records.length === 0) throw new Error("No medical records found");

    // Apply filters to each record's testResults
    const filteredRecords = records.map(record => {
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

        const warning = testResults.some(tr => tr.errorMessage)
            ? "Some test results have errors. Please review carefully."
            : null;

        return {
            visitDate: record.visitDate,
            diagnosis: record.diagnosis,
            testResults,
            notes: record.clinicalNotes || null,
            warning,
        };
    });

    // Log access (cho tất cả records)
    const userId = user?.username || user?.id || "anonymous";
    await MedicalRecord.updateMany(
        { patientId },
        { $push: { accessLog: { accessedBy: userId, accessedAt: new Date(), action: "viewDetail" } } }
    );

    return {
        patient: { id: patientId, ...patient.toObject() },
        medicalRecords: filteredRecords,
    };
};


export const updateRecordService = async (id, data, user) => {
    const { testResults, diagnosis, patientInfo } = data;

    const record = await MedicalRecord.findById(id);
    if (!record || record.isDeleted) throw new Error("Medical record not found");

    const userId = user?.username || user?.id || "anonymous";

    // Version history
    record.updateHistory.push({
        updatedBy: userId,
        updatedAt: new Date(),
        changedFields: Object.keys(data),
    });

    // Update patient info
    if (patientInfo) await Patient.findByIdAndUpdate(record.patientId, patientInfo, { new: true });

    if (testResults) record.testResults = testResults;
    if (diagnosis) record.diagnosis = diagnosis;
    record.updatedBy = userId;

    return await record.save();
};

// Soft delete record
export const deleteRecordService = async (id, user) => {
    const record = await MedicalRecord.findById(id);
    if (!record || record.isDeleted) throw new Error("Medical record not found");

   
 
    record.isDeleted = true;
    record.deletedAt = new Date();
    record.deletedBy = user?.username || user?.id || "anonymous";

    return await record.save();
};

export const getRecordByIdService = async (recordId, user) => {
    const record = await MedicalRecord.findById(recordId)
        .populate("patientId", "fullName dateOfBirth gender phone email address");

    if (!record || record.isDeleted) throw new Error("Medical record not found");

    // Log access
    const userId = user?.username || user?.id || "anonymous";
    record.accessLog.push({ accessedBy: userId, accessedAt: new Date(), action: "view" });
    await record.save();

    return record;
};
