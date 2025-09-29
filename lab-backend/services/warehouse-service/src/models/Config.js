import mongoose from "mongoose";
const Schema = mongoose.Schema;

const ConfigDataSchema = new Schema({  
    name: { type: String, required: true},
    description: { type: String, required: true }, 
    value: { type: String, required: true},
    }, {timestamps: true, versionKey: false});
export default mongoose.model('Config', ConfigDataSchema);