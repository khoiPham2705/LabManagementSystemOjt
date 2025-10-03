import TestOrder from "../models/TestOrder.js";
import axios from "axios";

// create
export const createTestOrderService = async (data, user) => {
  // validate
  if (!data.patientId) throw new Error("patientId is required");
  if (!data.testTypes || data.testTypes.length === 0) {
    throw new Error("At least one test type is required");
  }

  
  const response = await axios.get(`http://localhost:5000/api/patients/${data.patientId}`);
  const patient = response.data;
  if (!patient) throw new Error("Patient not found");

  
  const testOrder = new TestOrder({
    patientId: patient._id,
    patientName: patient.fullName,
    dateOfBirth: patient.dateOfBirth,
    gender: patient.gender,
    phone: patient.phone,
    address: patient.address,
    email: patient.email,
    testTypes: data.testTypes,
    status: data.status || "Pending",
    runDate: data.runDate,
    runBy: data.runBy,
    createLog: [
      { createdBy: user?.username || user?.id || "anonymous", createdAt: new Date() }
    ],
  });

  return await testOrder.save();
};

// get all
export const getAllTestOrdersService = async () => {
  return await TestOrder.find().sort({ createdAt: -1 });
  // TODO: SORT/SEAERCH/FILTER
};