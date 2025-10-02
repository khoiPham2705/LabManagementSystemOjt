import * as testOrderService from "../services/TestOrder.service.js";

export const createTestOrder = async (req, res) => {
    try{
        const testOrder = await testOrderService.createTestOrderService(req.body);
        res.status(201).json(testOrder);
    } catch (err) {
        res.status(400).json({ error: err.message });
    }
};