import * as testOrderService from "../services/TestOrder.service.js";

export const createTestOrder = async (req, res) => {
  try {
    const testOrder = await testOrderService.createTestOrderService(req.body, req.user);
    res.status(201).json(testOrder);
  } catch (err) {
    res.status(400).json({ error: err.message });
  }
};

export const getAllTestOrders = async (req, res) => {
  try {
    const result = await testOrderService.getAllTestOrdersService(req.query, req.user);
    if (!result.testOrders || result.testOrders.length === 0) {
      return res.status(200).json({ message: "No Data" });
    }
    res.status(200).json(result);
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
};


export const getTestOrderDetail = async (req, res) => {
  try {
    const detail = await testOrderService.getTestOrderDetailService(req.params.id, req.user);
    res.status(200).json(detail);
  } catch (err) {
    res.json({ message: "Test order not found"});
    res.status(404).json({ error: err.message });
  }
};

export const updateTestOrder = async (req, res) => {
    try {
        const result = await testOrderService.updateTestOrderService(req.params.id, req.body);
        res.json({ message: "Test Order updated successfully", record: updateTestOrder });
    } catch (err) {
        res.json({ message: "Test order not found"});
        res.status(400).json({ error: err.message });
    }
};

export const deleteTestOrder = async (req, res) => {
  try {
    const result = await testOrderService.deleteTestOrderService(req.params.id, req.user);
    res.status(200).json(result);
  } catch (err) {
    res.json({ message: "Test order not found"});
    res.status(404).json({ error: err.message });
  }
};
