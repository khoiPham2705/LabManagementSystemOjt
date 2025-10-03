import * as testOrderService from "../services/TestOrder.service.js";

export const createTestOrder = async (req, res) => {
  try {
    const testOrder = await testOrderService.createTestOrderService(req.body, req.user);
    res.status(201).json(testOrder);
  } catch (err) {
    console.error("❌ Create TestOrder error:", err.message);
    res.status(400).json({ error: err.message });
  }
};



//get all
export const getAllTestOrdersService = async (req, res) => {
    try {
        const testOrder = await testOrderService.getAllTestOrdersService();
        if (!testOrders || testOrders.length === 0) {
            return res.status(200).json({ message: "No Data" });
        }
        res.status(200).json(testOrders);
        
    } catch (err) {
        res.status(500).json({ error: err.message });
    }
}