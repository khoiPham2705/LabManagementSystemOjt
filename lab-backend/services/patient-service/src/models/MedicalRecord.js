import mongoose from "mongoose";

const MedicalRecordSchema = new mongoose.Schema(
  {
    patientId: { 
      type: mongoose.Schema.Types.ObjectId, 
      ref: "Patient", 
      required: true 
    },

    
    visitDate: { type: Date, default: Date.now }, 

    
    // linkedTestOrders: [
    //   { type: mongoose.Schema.Types.ObjectId, ref: "TestOrder" }
    // ],


    testResults: [
      {
        testType: { type: String, required: true }, // Tên xét nghiệm
        value: { type: String },  // Kết quả đo được.
        referenceRange: { type: String }, // Khoảng giá trị bình thường để so sánh.
        interpretation: { type: String }, // Nhận định của bác sĩ hoặc hệ thống
        instrumentUsed: { type: String }, // Tên thiết bị đã dùng để phân tích mẫu.
        reagentBatch: { type: String }, //lô của thuốc thử được dùng.
        reagentLot: { type: String }, // LOT của reagent
      }
    ],
    
    diagnosis: { type: String },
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
  { timestamps: true, versionKey: false }
);

export default mongoose.model("MedicalRecord", MedicalRecordSchema);