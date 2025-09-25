import mongoose from "mongoose";

const PatientSchema = new mongoose.Schema(
    {
        
        fullName: { 
            type: String,
            required: [true, "Full name is required"], 
            trim: true 
        },
        
        dateOfBirth: { 
            type: Date, 
            required: [true, "Date of Birth is required"]
        },
        
        
        
        gender: { 
            type: String, 
            enum: {
                values: ["Male", "Female", "Other"],
                message: "Gender must be Male, Female, or Other"
        }, 
            required: [true, "Gender is required"] 
        },
        
        
        
        
        phone: { 
            type: String,
            validate: {
                validator: v => /^\d{9,11}$/.test(v),
                message: props => `${props.value} is not a valid phone number!`
            }
        },

        
        address: {
            type: String,
            maxlength: [200, "Address cannot exceed 200 characters"]
        },
        
        email: { 
            type: String,
            validate: {
                validator: v => /^\S+@\S+\.\S+$/.test(v),
                message: props => `${props.value} is not a valid email!`
            }
        },

        lastTestDate: { type: Date }
    },
    { timestamps: true }
)

export default mongoose.model("Patient", PatientSchema);