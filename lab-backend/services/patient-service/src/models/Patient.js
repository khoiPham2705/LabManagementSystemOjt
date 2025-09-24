import mongoose from "mongoose";

const PatientSchema = new moogoose.Schema(
    {
        
        fullName: { type: String, required: true, trim: true },
        dateOfBirth: { type: Date, required: true },
        gender: { type: String, enum: ["Male", "Female", "Other"], required: true },
        phone: { type: String },
        address: { type: String },
        email: { type: String },

        lastTestDate: { type: Date }
    },
    { timestamps: true }
)

export default mongoose.model("Patient", PatientSchema);