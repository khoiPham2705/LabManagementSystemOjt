import MedicalRecord from "../models/MedicalRecord.js";

// Create 
export const createRecord = async (req, res) => {
    try {
        const record = await MedicalRecord.create(req.body);
        res.status(201).json(record);
    } catch (err) {
        res.status(400).json({ error: err.message });
    }
};

// View All Patient Medical Records
export const getAllRecords = async (req, res) => {
    try {
        const { page = 1, limit = 10, patientId, search } = req.query;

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
        const userId = req.user.username;
        await MedicalRecord.updateMany(
            { _id: { $in: records.map(r => r._id) } },
            { $push: { accessLog: { accessedBy: userId, accessedAt: new Date(), action: "view" } } }
        );

        res.json({ total, page: Number(page), limit: Number(limit), records });
    } catch (err) {
        res.status(500).json({ error: err.message });
    }
};


export const getRecordDetail = async (req, res) => {
    try {
        const { patientId } = req.params;
        const { startDate, endDate, testType, instrument } = req.query;

        //Find patient info
        const patient = await Patient.findById(patientId).select(
            "fullName dateOfBirth gender phone email address"
        );

        //Find that patient medical record
        const record = await MedicalRecord.findOne({
            patientId,
            isDeleted: false,
        });


        if (!record) {
            return res.status(404).json({ error: "Medical record not found" });
        }

        // filter 
        let testResults = record.testResults;

        if (startDate || endDate) {
            const visitDate = new Date(record.visitDate);
            testResults = testResults.filter(
                (tr) =>
                    (!startDate || visitDate >= new Date(startDate)) &&
                    (!endDate || visitDate <= new Date(endDate))
            );
        }

        if (testType) {
            testResults = testResults.filter((tr) => tr.testName === testType);
        }

        if (instrument) {
            testResults = testResults.filter(
                (tr) => tr.instrumentUsed === instrument
            );
        }

        // Check incomplete results
        let warning = null;
        if (testResults.some((tr) => tr.errorMessage)) {
            warning = "Some test results have errors. Please review carefully.";
        }

        // Log access for auditing
        record.accessLog = record.accessLog || [];
        record.accessLog.push({
            accessedBy: req.user.username || req.user.id,
            accessedAt: new Date(),
            action: "viewDetail",
        });
        await record.save();

        // Respond
        res.json({
            patient,
            medicalRecord: {
                visitDate: record.visitDate,
                testResults,
                clinicalNotes: record.clinicalNotes,
                warning,
            },
        });


    } catch (err) {
        res.status(500).json({ error: err.message });
    }
}



// Update 
export const updateRecord = async (req, res) => {
    try {
        const { id } = req.params;
        const { updatedBy, testResults, clinicalNotes, patientInfo } = req.body;

        const record = await MedicalRecord.findById(id);
        if (!record || record.isDeleted) {
            return res.status(404).json({ error: "Medical record not found" });
        }


        // version history
        record.updateHistory.push({
            updatedBy,
            updatedAt: new Date(),
            changedFields: Object.keys(req.body),
        })

        // Update patient info
        if (patientInfo) {
            await Patient.findByIdAndUpdate(record.patientId, patientInfo, { new: true });
        }

        // Update other info
        if (testResults) record.testResults = testResults;
        if (clinicalNotes) record.clinicalNotes = clinicalNotes;
        record.updatedBy = updatedBy;

        // Save record
        const updatedRecord = await record.save();

        res.json({ message: "Medical record updated successfully", record: updatedRecord });



    } catch (err) {
        res.status(400).json({ error: err.message });
    }
};

// Soft delete 
export const deleteRecord = async (req, res) => {
    try {

        const { id } = req.params
        const deletedBy = req.user.username

        const record = await MedicalRecord.findById(id);
        if (!record || record.isDeleted) {
            return res.status(404).json({ error: "Medical record not found" });
        }

        // check pending test order
        const linkedOrder = await TestOrder.exists({
            medicalRecordId: id,
            status: { $in: ["Pending", "Ongoing"] },
        });
        if (linkedOrder) {
            return res.status(400).json({ error: "Cannot delete: linked test orders exist" });
        }


        // soft delete
        record.isDeleted = true;
        record.deletedAt = new Date();
        record.deletedBy = req.body.deletedBy || "Unknown";

        await record.save();

        res.json({ message: "Medical record deleted (soft delete)" });
    } catch (err) {
        res.status(500).json({ error: err.message });
    }
};
