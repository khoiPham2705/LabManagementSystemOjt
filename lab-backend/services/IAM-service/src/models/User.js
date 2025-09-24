import mongoose from "mongoose";
const UserSchema = new mongoose.Schema({
  email: { type: String, required: true, unique: true, index: true },
  passwordHash: { type: String, required: true },
  fullName: { type: String, required: true, trim: true },
  roles: [{ type: mongoose.Schema.Types.ObjectId, ref: "Role" }],
  isActive: { type: Boolean, default: true },
}, { timestamps: true });

UserSchema.index({ isActive: 1 });
UserSchema.index({ roles: 1 });

export default mongoose.model("User", UserSchema);
