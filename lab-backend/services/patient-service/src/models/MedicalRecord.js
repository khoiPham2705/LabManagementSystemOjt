import mongoose from "mongoose";

const MedicalRecordSchema = new mongoose.Schema(
  {
    patientId: { 
      type: mongoose.Schema.Types.ObjectId, 
      ref: "Patient", 
      required: true 
    },

    
    visitDate: { type: Date, default: Date.now }, 


    testResults: [
      {
        testName: { type: String, required: true },
        value: { type: String },
        referenceRange: { type: String },
        interpretation: { type: String },
        instrumentUsed: { type: String },
        reagentBatch: { type: String },
        reagentLot: { type: String },
        errorMessage: { type: String }
      }
    ],

    clinicalNotes: { type: String },
    

    // Audit log
    updatedBy: { type: String }, 
    updateHistory: [
      {
        updatedBy: String,
        updatedAt: { type: Date, default: Date.now },
        changedFields: [String],
      },
    ],

    accessLog: [
  {
    accessedBy: { type: String },   
    accessedAt: { type: Date, default: Date.now },
    action: { type: String, default: "view" } 
  }
  ] ,


    // Soft delete
    isDeleted: { type: Boolean, default: false },
    deletedAt: { type: Date },
    deletedBy: { type: String },
  
  },
  { timestamps: true }
);

export default mongoose.model("MedicalRecord", MedicalRecordSchema);