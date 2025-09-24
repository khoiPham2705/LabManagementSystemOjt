import mongoose from "mongoose";

const UserSchema = new mongoose.Schema({
  fullName:   { type: String, required: true, trim: true },
  email:      { type: String, required: true, unique: true, index: true, trim: true, lowercase: true },
  passwordHash: { type: String, required: true },
  identifyNumber: { type: String, unique: true, sparse: true, trim: true }, 
  phoneNumber:    { type: String, index: true, trim: true },

  gender: {
    type: String,
    enum: ["MALE", "FEMALE"],
    required: true,
  },

  roles:       [{ type: mongoose.Schema.Types.ObjectId, ref: "Role" }],
  isActive:    { type: Boolean, default: true },
}, { timestamps: true });

UserSchema.index({ identifyNumber: 1 }, { unique: true, sparse: true });
UserSchema.index({ phoneNumber: 1 });

export default mongoose.model("User", UserSchema);
