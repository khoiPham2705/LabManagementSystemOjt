import mongoose from "mongoose";
const RoleSchema = new mongoose.Schema({
  name: { type: String, required: true, trim: true },
  code: { type: String, required: true, unique: true, index: true },
  description: { type: String, default: "" },
  privileges: [{ type: String, index: true }],
  isDefault: { type: Boolean, default: false }
}, { timestamps: true });

RoleSchema.index({ name: 1 });
export default mongoose.model("Role", RoleSchema);
