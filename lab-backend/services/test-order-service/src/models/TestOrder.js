import mongoose from "mongoose";

const TestOrderSchema = new mongoose.Schema(
    {
        patientId: { type:mongoose.Schema.Types.ObjectId, ref: "Patient", require: true },

        patientName: { type: String, require: true },
        dateOfBirth: { type: Date, require: true },
        age: { type: Number, require: true },
        gender: { type: String, require: true },
        phone: { type: Number, require: true },
        address: { type: Number, require: true },

        status: {
            type: String,
            enum: ["Pending", "Cancelled", "Completed"],
            default: "Pending",
        },

        // Audit
        createBy: { type: [String], default: [] },
        runBy: { type: String },
        runAt: { type: Date },

        comment: { type: [String], default: [] }
    },

    { timestamps: true, versionKey: false }
)

export default mongoose.model("TestOrder", TestOrderSchema)