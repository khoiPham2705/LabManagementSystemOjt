import TestOrder from "../models/TestOrder.js";

//create
export const createTestOrderService = async (data) => {
    const testOrder = new TestOrder(data);
    return await testOrder.save();
}