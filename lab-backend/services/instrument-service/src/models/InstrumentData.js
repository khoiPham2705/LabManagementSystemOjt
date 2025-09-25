import mongoose from "mongoose";
const Schema = mongoose.Schema;

const instrumentDataSchema = new Schema({
  
    testId: { type: String, required: true },
    result: { type: String, required: true }, 
    }, {timestamps: true, versionKey: false});
export default mongoose.model('Instrument', instrumentDataSchema);