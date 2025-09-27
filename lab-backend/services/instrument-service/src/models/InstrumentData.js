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
        type: mongoose.Schema.Types.ObjectId,
        ref: "Reagent", // reference to Reagent model
      },
    ],



        // Configurations: references from warehouse-service
    configurations: [{ type: mongoose.Schema.Types.ObjectId, ref: "Config" }],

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
