import mongoose from "mongoose";
const Schema = mongoose.Schema;

const instrumentSchema = new Schema(
  {
    
    name: { type: String, required: true }, 

    status: {
      type: String,
      enum: ["Ready", "Maintenance", "Inactive"],
      default: "Ready",
    },

    reagents: [
      {
        name: { type: String, required: true },
        level: { type: Number, required: true }, 
        unit: { type: String, default: "ml" }, 
      },
    ],

    configurations: [
      {
        key: { type: String, required: true }, 
        value: { type: String, required: true },
      },
    ],

    lastModeChange: {
      previous: { type: String },
      new: { type: String },
      reason: { type: String },
      user: { type: String }, 
      time: { type: Date },
    },
  },
  { timestamps: true, versionKey: false }
);

export default mongoose.model("Instrument", instrumentSchema);
