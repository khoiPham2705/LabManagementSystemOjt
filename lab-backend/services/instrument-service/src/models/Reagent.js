import mongoose from "mongoose";
const Schema = mongoose.Schema;

const ReagentDataSchema = new Schema({
    name: { type: String, required: true},
    description: {type: String, required: true},
    catalogNumber: { type: String, required: true},
    manufacturer: { type: String, required: true }, 
    }, {timestamps: true, versionKey: false});
export default mongoose.model('Reagent', ReagentDataSchema);