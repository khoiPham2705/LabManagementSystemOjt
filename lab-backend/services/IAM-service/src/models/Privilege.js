import mongoose from "mongoose";
const PrivilegeSchema = new mongoose.Schema({
    privilegeName: { type: String, required: true, trim: true },
});
PrivilegeSchema.index({ privilegeName: 1 });
export default mongoose.model("Privilege", PrivilegeSchema);