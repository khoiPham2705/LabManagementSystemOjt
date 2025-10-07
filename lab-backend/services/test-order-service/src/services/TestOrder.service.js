import TestOrder from "../models/TestOrder.js";
import axios from "axios";

//  Create
export const createTestOrderService = async (data, user) => {
  if (!data.patientId) throw new Error("patientId is required");
  if (!data.testTypes || data.testTypes.length === 0) {
    throw new Error("At least one test type is required");
  }

  // Get patient from patient-service
  const response = await axios.get(`http://localhost:5001/api/patients/${data.patientId}`);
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
    runAt: data.runAt,
    runBy: data.runBy,
    createdBy: user?.username || user?.id || "anonymous",
    comment: data.comment || [],
  });

  return await testOrder.save();
};

// View all
export const getAllTestOrdersService = async ({
  page = 1,
  limit = 10,
  search,
  sortBy = "createdAt",
  sortOrder = "desc",
  status,
  startDate,
  endDate
}) => {
  let query = { isDeleted: false };

  if (search) {
    const regex = new RegExp(search, "i");
    query.$or = [{ patientName: regex }, { phone: regex }];
    if (/^[0-9a-fA-F]{24}$/.test(search)) query.$or.push({ patientId: search });
  }

  if (status) query.status = status;

  if (startDate || endDate) {
    query.createdAt = {};
    if (startDate) query.createdAt.$gte = new Date(startDate);
    if (endDate) query.createdAt.$lte = new Date(endDate);
  }

  const sortDir = sortOrder === "asc" ? 1 : -1;
  const sortQuery = { [sortBy]: sortDir };

  const testOrders = await TestOrder.find(query)
    .skip((page - 1) * limit)
    .limit(Number(limit))
    .sort(sortQuery)
    .lean();

  const total = await TestOrder.countDocuments(query);

  const getAge = dob =>
    dob ? Math.floor((Date.now() - new Date(dob)) / (365 * 24 * 60 * 60 * 1000)) : null;

  const formattedOrders = testOrders.map(order => ({
    _id: order._id,
    patientName: order.patientName,
    age: getAge(order.dateOfBirth),
    gender: order.gender,
    phone: order.phone,
    status: order.status,
    createdAt: order.createdAt,
    createdBy: order.createdBy,
    runAt: order.runAt,
    runBy: order.runBy,
  }));

  return {
    total,
    page: Number(page),
    limit: Number(limit),
    testOrders: formattedOrders.length > 0 ? formattedOrders : [],
  };
};


//  Get test order detail by ID
export const getTestOrderDetailService = async (id, user) => {

  // get test order
  const testOrder = await TestOrder.findById(id).lean();
  if (!testOrder) throw new Error("Test order not found");
  if (testOrder.isDeleted) throw new Error("Test order not found");


  const getAge = dob =>
    dob ? Math.floor((Date.now() - new Date(dob)) / (365 * 24 * 60 * 60 * 1000)) : null;

  const detail = {
    _id: testOrder._id,
    patientName: testOrder.patientName,
    age: getAge(testOrder.dateOfBirth),
    gender: testOrder.gender,
    phone: testOrder.phone,
    address: testOrder.address,
    status: testOrder.status,
    testTypes: testOrder.testTypes,
    createdAt: testOrder.createdAt,
    createdBy: testOrder.createdBy,
    runAt: testOrder.runAt,
    runBy: testOrder.runBy,
    comments: testOrder.comment?.length ? testOrder.comment : [],


    //TODO : Test Result
  };


  return detail;
};

export const updateTestOrderService = async (id, data, user) => {
  const testOrder = await TestOrder.findById(id);
  if (!testOrder || testOrder.isDeleted) throw new Error("Test order not found");

  const userId = user?.username || user?.id || "anonymous";

  // Validation
  const requiredFields = ["patientName", "dateOfBirth", "gender", "address", "phone"];
  for (const field of requiredFields) {
    if (!data[field]) throw new Error(`${field} is required`);
  }
  if (data.email && !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(data.email)) {
    throw new Error("Invalid email format");
  }


  const changedFields = [];
  for (const key of Object.keys(data)) {
  const oldVal = testOrder[key];
  let newVal = data[key];

    // date in mongodb is date object, so need to be convert to iso string for comparison
  if (key === "dateOfBirth" && newVal) {
    newVal = new Date(newVal).toISOString();
  }
  const oldValNormalized = oldVal instanceof Date ? oldVal.toISOString() : oldVal;


  if (JSON.stringify(oldValNormalized) !== JSON.stringify(newVal)) {
    changedFields.push(key);
    testOrder[key] = data[key];
  }
}

  if (changedFields.length === 0) {
    throw new Error("No fields were changed");
  }

  //  Audit log
  testOrder.updateHistory.push({
    updatedBy: userId,
    updatedAt: new Date(),
    changedFields,
  });

  testOrder.updatedBy = userId;
  testOrder.updatedAt = new Date();

  return await testOrder.save();
};



export const deleteTestOrderService = async (id, user) => {
  const testOrder = await TestOrder.findById(id);
  if (!testOrder || testOrder.isDeleted) throw new Error("Test order not found");

  const userId = user?.username || user?.id || "anonymous";

  // Audit logging
  testOrder.updateHistory.push({
    updatedBy: userId,
    updatedAt: new Date(),
    changedFields: ["isDeleted", "deletedAt", "deletedBy"],
  });

  // Soft delete
  testOrder.isDeleted = true;
  testOrder.deletedAt = new Date();
  testOrder.deletedBy = userId;


  return await testOrder.save();

};