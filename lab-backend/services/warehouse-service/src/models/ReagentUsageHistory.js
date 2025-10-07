import mongoose from "mongoose";
const Schema = mongoose.Schema;

const reagentUsageHistorySchema = new Schema(
  {
    reagentId: { type: String, required: true },
    instrumentId: { type: mongoose.Schema.Types.ObjectId, ref: "Instrument" },
    reagentInfo: {
      name: String,
      catalogNumber: String,
      manufacturer: String,
    },
    action: {
      type: String,
      enum: ["Used", "Discarded", "Transferred"],
      default: "Used",
    },
    quantityUsed: { type: Number, required: true },
    unitOfMeasure: { type: String, required: true },
    performedBy: { type: mongoose.Schema.Types.ObjectId, ref: "User", required: true },
    timestamp: { type: Date, default: Date.now },
  },
  { timestamps: true, versionKey: false }
);

export default mongoose.model("ReagentUsageHistory", reagentUsageHistorySchema);
