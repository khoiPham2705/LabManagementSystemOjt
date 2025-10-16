import MedicalRecord from "../models/MedicalRecord.js";
import Patient from "../models/Patient.js";


// Create 
export const createRecordService = async (data) => {


    // validate
    if (!data.patientId) throw new Error("patientId is required");
    if (!data.diagnosis) throw new Error("diagnosis is required");

    // check test type
    // ? prevent undefined when testresults null
    if (data.testResults?.length > 0) {
        for (const [index, tr] of data.testResults.entries()) {
            if (!tr.testType || tr.testType.trim() === "") {
                throw new Error(`Test result #${index + 1} is missing testType`);
            }
        }
    }


    // check if patient exist
    const patient = await Patient.findById(data.patientId);
    if (!patient) throw new Error("Patient not found");

    const record = new MedicalRecord(data);
    return await record.save();
};

// Get all medical records with search, sort, filter
export const getAllRecordsService = async ({
    page = 1,
    limit = 10,
    search,
    sortBy = "visitDate",
    sortOrder = "desc",
    testType,
    instrument,
    startDate,
    endDate
}, user) => {
    let query = { isDeleted: false };

    //  Search by patient name, patientId, diagnosis
    if (search) {
        const regex = new RegExp(search, "i");

        // find by patient name
        const patientMatches = await Patient.find({ fullName: regex }).select("_id");
        const patientIds = patientMatches.map(p => p._id);

        query.$or = [
            { patientId: { $in: patientIds } }
        ];

        // check if search keyword is 24 hex (true) --> find with patientid
        if (/^[0-9a-fA-F]{24}$/.test(search)) {
            query.$or.push({ patientId: search });
        }

        // find by date
        if (!isNaN(Date.parse(search))) {
            const date = new Date(search);
            const nextDay = new Date(date);
            nextDay.setDate(date.getDate() + 1);

            query.$or.push({
                visitDate: { $gte: date, $lt: nextDay }
            });
        }
    }


    //  Filter by Date range
    if (startDate || endDate) {
        query.visitDate = {};
        if (startDate) query.visitDate.$gte = new Date(startDate);
        if (endDate) query.visitDate.$lte = new Date(endDate);
    }

    //using RegExp- regular expression
    // i is flag == case-insensitive
    //  Filter by testType
    if (testType) {
        query["testResults.testType"] = { $regex: new RegExp(testType, "i") };
    }

    //  Filter by instrument
    if (instrument) {
        query["testResults.instrumentUsed"] = { $regex: new RegExp(instrument, "i") };
    }

    //  Sorting
    // set sort 
    // 1 = asc -1 = desc
    const sortDir = sortOrder === "asc" ? 1 : -1;
    let sortQuery = {};

    if (sortBy === "name") {
        sortQuery = { "patientId.fullName": sortDir };
    } else if (sortBy === "age") {
        sortQuery = { "patientId.dateOfBirth": sortDir };
    } else {
        sortQuery[sortBy] = sortDir;
    }

    //  Query DB
    const records = await MedicalRecord.find(query)
        .populate("patientId", "fullName dateOfBirth gender")  // join table patient to get patient data
        .skip((page - 1) * limit) // pagination
        .limit(Number(limit))
        .sort(sortQuery)
        .lean();  // return object js 

    // sort again after querydb ( for data that in patient table)
    if (sortBy === "name") {
        records.sort((a, b) =>
            sortDir * a.patientId.fullName.localeCompare(b.patientId.fullName)
        );
    } else if (sortBy === "age") {
        const getAge = dob => dob ? Math.floor((Date.now() - new Date(dob)) / (365 * 24 * 60 * 60 * 1000)) : 0;
        records.sort((a, b) =>
            sortDir * (getAge(a.patientId.dateOfBirth) - getAge(b.patientId.dateOfBirth))
        );
    }

    const total = await MedicalRecord.countDocuments(query);

    // Log access
    const userId = user?.username || user?.id || "anonymous";
    // get all created medical record and update its access log
    await MedicalRecord.updateMany(
        // get all created medical record id
        { _id: { $in: records.map(r => r._id) } },
        { $push: { accessLog: { accessedBy: userId, accessedAt: new Date(), action: "view" } } }
    );

    return { total, page: Number(page), limit: Number(limit), records };
};




// Get all record for a patient
export const getRecordDetailService = async (patientId, queryParams, user) => {
    const { startDate, endDate, testType, instrument } = queryParams;

    // Get Patient info
    const patient = await Patient.findById(patientId).select(
        "fullName dateOfBirth gender phone email address"
    );
    if (!patient) throw new Error("Patient not found");

    // Get all records for this patient
    let records = await MedicalRecord.find({ patientId, isDeleted: false })
        .sort({ visitDate: -1 }); // -1 = desc

    if (!records || records.length === 0) throw new Error("No medical records found");

    // Filter records by visitDate
    if (startDate || endDate) {
        records = records.filter(record => {
            const visitDate = new Date(record.visitDate);
            return (!startDate || visitDate >= new Date(startDate)) &&
                (!endDate || visitDate <= new Date(endDate));
        });
    }

    // map --> scan all entity in array, and create new array
    // Apply filters to each record's testResults (testType, instrument)
    const filteredRecords = records.map(record => {
        let testResults = record.testResults;

        if (testType) testResults = testResults.filter(tr => tr.testType === testType);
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
  const changedFields = [];

  // Validation
  if (typeof diagnosis === "string" && diagnosis.trim() === "") {
    throw new Error("Diagnosis cannot be empty");
  }

  
  if (Array.isArray(testResults)) {
    for (const [index, tr] of testResults.entries()) {
      if (!tr.testType || tr.testType.trim() === "") {
        throw new Error(`Test result #${index + 1} is missing testType`);
      }
    }

    if (JSON.stringify(record.testResults) !== JSON.stringify(testResults)) {
      record.testResults = testResults;
      changedFields.push("testResults");
    }
  }

  
  if (patientInfo) {
    await Patient.findByIdAndUpdate(record.patientId, patientInfo, { new: true });
    changedFields.push("patientInfo");
  }

  
  if (diagnosis !== undefined && record.diagnosis !== diagnosis) {
    record.diagnosis = diagnosis;
    changedFields.push("diagnosis");
  }

  if (clinicalNotes !== undefined && record.clinicalNotes !== clinicalNotes) {
    record.clinicalNotes = clinicalNotes;
    changedFields.push("clinicalNotes");
  }

  
  if (changedFields.length > 0) {
    record.updateHistory.push({
      updatedBy: userId,
      updatedAt: new Date(),
      changedFields,
    });

    record.updatedBy = userId;
    record.updatedAt = new Date();

    await record.save();
  }

  return record;
};



// Soft delete record
export const deleteRecordService = async (id, user) => {
    const record = await MedicalRecord.findById(id);
    if (!record || record.isDeleted) throw new Error("Medical record not found");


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
