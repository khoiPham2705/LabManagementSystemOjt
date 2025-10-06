import mongoose from "mongoose";

const TestOrderSchema = new mongoose.Schema(
    {
        patientId: { type: mongoose.Schema.Types.ObjectId, ref: "Patient", require: true },

        patientName: { type: String },
        dateOfBirth: { type: Date },
        age: { type: Number },
        gender: { type: String, enum: ["Male", "Female"] },
        phone: { type: String },
        address: { type: String },

        status: {
            type: String,
            enum: ["Pending", "Cancelled", "Completed"],
            default: "Pending",
        },


        testTypes: [
            { type: String, required: true }
        ],

        // Audit
        createLog: [
            {
                createdBy: { type: String, required: true },
                createdAt: { type: Date, default: Date.now },
            },
        ],
        runBy: { type: String },
        runAt: { type: Date },

        comment: { type: [String], default: [] }


        // testResults: [
        //     { type: mongoose.Schema.Types.ObjectId, ref: "TestResult" }
        // ],
    },

    { timestamps: true, versionKey: false }
)

export default mongoose.model("TestOrder", TestOrderSchema)