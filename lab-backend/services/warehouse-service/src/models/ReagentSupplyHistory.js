import mongoose from "mongoose";
const Schema = mongoose.Schema;

const reagentSupplyHistorySchema = new Schema(
  {
    reagentId: { type: String, required: true }, // ID from Instrument Service
    instrumentId: { type: mongoose.Schema.Types.ObjectId, ref: "Instrument" },

    reagentInfo: {
      name: String,
      catalogNumber: String,
      manufacturer: String,
      casNumber: String,
    },

    vendor: {
      vendorId: { type: mongoose.Schema.Types.ObjectId, ref: "Vendor" },
      name: { type: String, required: true },
    },

    supplyOrder: {
      poNumber: { type: String, required: true },
      orderDate: { type: Date, required: true },
      receiptDate: { type: Date, required: true },
      quantityReceived: { type: Number, required: true },
      unitOfMeasure: { type: String, required: true },
    },

    batchInfo: {
      lotNumber: { type: String, required: true },
      expirationDate: { type: Date, required: true },
    },

    receiving: {
      receivedBy: { type: mongoose.Schema.Types.ObjectId, ref: "User", required: true },
      storageLocation: { type: String },
      receivedAt: { type: Date, default: Date.now },
    },

    status: {
      type: String,
      enum: ["Received", "Partial Shipment", "Returned"],
      default: "Received",
    },
  },
  { timestamps: true, versionKey: false }
);

export default mongoose.model("ReagentSupplyHistory", reagentSupplyHistorySchema);
