import mongoose from "mongoose";
const RoleSchema = new mongoose.Schema({
  roleName: { type: String, required: true, trim: true },
  roleCode: { type: String, required: true, unique: true, index: true },
  roleDescription: { type: String, default: "" },
  privileges: [{ type: String, index: true }],
  isDefault: { type: Boolean, default: false }
}, { timestamps: true });

RoleSchema.index({ roleName: 1 });
export default mongoose.model("Role", RoleSchema);
