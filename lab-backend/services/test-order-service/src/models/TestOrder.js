import mongoose from "mongoose";

const TestOrderSchema = new mongoose.Schema(
    {
        patientId: { type: mongoose.Schema.Types.ObjectId, ref: "Patient", required: true },

        patientName: { type: String },
        dateOfBirth: { type: Date },
        age: { type: Number },
        gender: { type: String, enum: ["Male", "Female"] },
        phone: { type: String },
        email: { type: String, required: true },
        address: { type: String },

        status: {
            type: String,
            enum: ["Pending", "Cancelled", "Completed"],
            default: "Pending",
        },


        testTypes: [{ type: String, required: true }],

        // Audit
        createdBy: { type: String, required: true },
        updatedBy: { type: String },
        updateHistory: [
            {
                updatedBy: String,
                updatedAt: { type: Date, default: Date.now },
                changedFields: [String],
            },
        ],
        runBy: { type: String },
        runAt: { type: Date },

        comment: { type: [String], default: [] },


        // Soft delete
        isDeleted: { type: Boolean, default: false },
        deletedAt: { type: Date },
        deletedBy: { type: String },

        // testResults: [
        //     { type: mongoose.Schema.Types.ObjectId, ref: "TestResult" }
        // ],
    },

    { timestamps: true, versionKey: false }
)

export default mongoose.model("TestOrder", TestOrderSchema)