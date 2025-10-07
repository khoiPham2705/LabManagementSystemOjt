import * as recordService from "../services/medicalRecord.service.js";

// Create
export const createRecord = async (req, res) => {
    try {
        const record = await recordService.createRecordService(req.body);
        res.status(201).json(record);
    } catch (err) {
        res.status(400).json({ error: err.message });
    }
};

// Get all records
export const getAllRecords = async (req, res) => {
    try {
        const result = await recordService.getAllRecordsService(req.query, req.user);
        res.json(result);
    } catch (err) {
        res.status(500).json({ error: err.message });
    }
};

// Get all patient's medical record
export const getRecordDetail = async (req, res) => {
    try {
   
        const patientId = req.params.patientId; 
        
        const result = await recordService.getRecordDetailService(
            patientId, 
            req.query, 
            req.user
        );
        res.json(result);
    } catch (err) {    
        const status = err.message.includes("Unauthorized") ? 403 : 404;
        res.status(status).json({ error: err.message });
    }
};

// Update record
export const updateRecord = async (req, res) => {
    try {
        const updatedRecord = await recordService.updateRecordService(req.params.id, req.body);
        res.json({ message: "Medical record updated successfully", record: updatedRecord });
    } catch (err) {
        res.status(400).json({ error: err.message });
    }
};

// Soft delete
export const deleteRecord = async (req, res) => {
    try {
        const deleted = await recordService.deleteRecordService(req.params.id, req.user);
        res.json({ message: "Medical record deleted (soft delete)", record: deleted });
    } catch (err) {
        res.json({ message: "Medical record not found"});
        res.status(400).json({ error: err.message });
    }
};


export const getRecordById = async (req, res) => {
    try {
        const recordId = req.params.recordId;
        const result = await recordService.getRecordByIdService(recordId, req.user);
        res.json(result);
    } catch (err) {
        const status = err.message.includes("not found") ? 404 : 500;
        res.json({ message: "Medical record not found"});
        res.status(status).json({ error: err.message });
    }
};
