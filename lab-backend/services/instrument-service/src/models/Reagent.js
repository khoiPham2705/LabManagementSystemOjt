import mongoose from "mongoose";
const Schema = mongoose.Schema;
const lotNumberRegex = /^[A-Za-z0-9-_]+$/;
const ReagentDataSchema = new Schema({
    name: { type: String, required: true},
    description: {type: String, required: true},
    catalogNumber: { type: String, required: true},
    manufacturer: { type: String, required: true }, 
    lotNumber: {type: String, required: true, trim:true, match: [lotNumberRegex, "Lot number is invalid (only accept letters, number, - and _)"]},
    expirationDate: {type: Date, required: true, 
        validate: {
            // Check if date input is not null and not in the past or present
            validator: (v) => {
                if (!v) return false;
                const today = new Date();
                today.setHours(0, 0, 0, 0);   // reset to midnight
                const exp = new Date(v);
                exp.setHours(0, 0, 0, 0);
                return exp >= today;
            },
            message: "Expiration date must be in the current or future"
        }

    }
    }, {timestamps: true, versionKey: false,  
toJSON: {
  transform: (doc, ret) => {
    if (ret.expirationDate) {
      ret.expirationDate = ret.expirationDate.toISOString().split("T")[0];
    }
    return ret;
  }
}

    });
export default mongoose.model('Reagent', ReagentDataSchema);