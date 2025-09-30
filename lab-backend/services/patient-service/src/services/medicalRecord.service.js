import MedicalRecord from "../models/MedicalRecord.js";
import Patient from "../models/Patient.js";


// Create 
export const createRecordService = async (data) => {
    

    // validate
    if (!data.patientId) throw new Error("patientId is required");
    if (!data.diagnosis) throw new Error("diagnosis is required");


    const patient = await Patient.findById(data.patientId);
    if (!patient) throw new Error("Patient not found");

    const record = new MedicalRecord(data);
    return await record.save();
};

// Get all medical records with search, sort, filter
export const getAllRecordsService = async ({ 
    // default data
    page = 1, 
    limit = 10, 
    search, 
    sortBy = "dateOfVisit", 
    order = "desc",
    testName,
    instrument,
    startDate,
    endDate
}, user) => {
    let query = { isDeleted: false };

    //  Search: by name, patientId, dateOfVisit
    if (search) {
        const regex = new RegExp(search, "i");
        query.$or = [
            { "patientInfo.fullName": regex },
            { diagnosis: regex },
            { dateOfVisit: regex }
        ];

       
        if (/^[0-9a-fA-F]{24}$/.test(search)) {
            query.$or.push({ patientId: search });
        }
    }

    // Filter by Date range
    if (startDate || endDate) {
        query.dateOfVisit = {};
        if (startDate) query.dateOfVisit.$gte = new Date(startDate);
        if (endDate) query.dateOfVisit.$lte = new Date(endDate);
    }

    // Filter by testName
    if (testName) {
        query["testResults.testName"] = { $regex: new RegExp(testName, "i") };
    }

    // Filter by instrument
    if (instrument) {
        query["testResults.instrumentUsed"] = { $regex: new RegExp(instrument, "i") };
    }

    // Sorting
    const sortOrder = order === "asc" ? 1 : -1;
    let sortQuery = {};
    if (sortBy === "name") {
        sortQuery["patientInfo.fullName"] = sortOrder;
    } else {
        sortQuery[sortBy] = sortOrder;
    }

    // Query DB
    const records = await MedicalRecord.find(query)
        .populate("patientId", "fullName dateOfBirth gender")
        .skip((page - 1) * limit)
        .limit(Number(limit))
        .sort(sortQuery);

    const total = await MedicalRecord.countDocuments(query);

    // Log access
    const userId = user?.username || user?.id || "anonymous";
    await MedicalRecord.updateMany(
        { _id: { $in: records.map(r => r._id) } },
        { $push: { accessLog: { accessedBy: userId, accessedAt: new Date(), action: "view" } } }
    );

    return { total, page: Number(page), limit: Number(limit), records };
};



// Get all record for a patient
export const getRecordDetailService = async (patientId, queryParams, user) => {
    const { startDate, endDate, testName, instrument } = queryParams;

    // Patient info
    const patient = await Patient.findById(patientId).select(
        "fullName dateOfBirth gender phone email address"
    );
    if (!patient) throw new Error("Patient not found");

    // Get all records for this patient
    let records = await MedicalRecord.find({ patientId, isDeleted: false })
        .sort({ visitDate: -1 });

    if (!records || records.length === 0) throw new Error("No medical records found");

    // Filter records by visitDate
    if (startDate || endDate) {
        records = records.filter(record => {
            const visitDate = new Date(record.visitDate);
            return (!startDate || visitDate >= new Date(startDate)) &&
                   (!endDate   || visitDate <= new Date(endDate));
        });
    }

    // Apply filters to each record's testResults (testname, instrument)
    const filteredRecords = records.map(record => {
        let testResults = record.testResults;

        if (testName) testResults = testResults.filter(tr => tr.testName === testName);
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
    })

    .filter(record => record.testResults.length > 0); // dont take medicalrecord that dont have testresult

    // Log access 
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


// Update
export const updateRecordService = async (id, data, user) => {
    const { testResults, diagnosis, patientInfo, clinicalNotes } = data;

    const record = await MedicalRecord.findById(id);
    if (!record || record.isDeleted) throw new Error("Medical record not found");

    const userId = user?.username || user?.id || "anonymous";

    // Update version history
    record.updateHistory.push({
        updatedBy: userId,
        updatedAt: new Date(),
        changedFields: Object.keys(data),
    });

    // Validation
    if (diagnosis !== undefined && diagnosis.trim() === "") {
        throw new Error("Diagnosis cannot be empty");
    }

    // Update patient info
    if (patientInfo) {
        await Patient.findByIdAndUpdate(record.patientId, patientInfo, { new: true });
    }

    if (testResults !== undefined) record.testResults = testResults;
    if (diagnosis !== undefined) record.diagnosis = diagnosis;
    if (clinicalNotes !== undefined) record.clinicalNotes = clinicalNotes;

    record.updatedBy = userId;

    return await record.save();
};

// Soft delete record
export const deleteRecordService = async (id, user) => {
    const record = await MedicalRecord.findById(id);
    if (!record || record.isDeleted) throw new Error("Medical record not found");

   
    // TODO: Prevent deletion if patient has pending test orders


    //  Audit logging
    const userId = user?.username || user?.id || "anonymous";
    record.updateHistory.push({
        updatedBy: userId,
        updatedAt: new Date(),
        changedFields: ["isDeleted", "deletedAt", "deletedBy"],
    });


    // Soft Delete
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
