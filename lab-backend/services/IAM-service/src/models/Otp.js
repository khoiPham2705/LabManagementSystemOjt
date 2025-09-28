import mongoose from "mongoose";
const OtpSchema = new mongoose.Schema({
  email:      { type: String, required: true, index: true, trim: true, lowercase: true },
  code:       { type: String, required: true },
  expireAt:   { type: Date, required: true, index: { expireAfterSeconds: 0 } }, // TTL index
}, { timestamps: true });

export default mongoose.model("Otp", OtpSchema);
