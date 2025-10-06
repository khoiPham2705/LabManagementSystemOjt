import ReagentSupplyHistory from "../models/ReagentSupplyHistory.js";
import Instrument from "../models/InstrumentData.js";
import reagentClient from "../clients/instrumentClient.js";

export const createReagentSupply = async (req, res, next) => {
  try {
    const {
      reagentId, instrumentId, vendorId, vendorName,
      poNumber, orderDate, receiptDate,
      quantityReceived, unitOfMeasure, lotNumber,
      expirationDate, receivedBy, storageLocation,
    } = req.body;

    const instrument = await Instrument.findById(instrumentId);
    if (!instrument) return res.status(404).json({ message: "Instrument not found" });

// Fetch data
    const { data: reagent } = await reagentClient.get(`/reagents/${reagentId}`);
    if (!reagent) return res.status(404).json({ message: "Reagent not found in Instrument Service" });

    // Create supply record
    const record = await ReagentSupplyHistory.create({
      reagentId,
      instrumentId,
      reagentInfo: {
        name: reagent.name,
        catalogNumber: reagent.catalogNumber,
        manufacturer: reagent.manufacturer,
        casNumber: reagent.casNumber,
      },
      vendor: { vendorId, name: vendorName },
      supplyOrder: { poNumber, orderDate, receiptDate, quantityReceived, unitOfMeasure },
      batchInfo: { lotNumber, expirationDate },
      receiving: { receivedBy, storageLocation },
    });

    res.status(201).json({ message: "Reagent supply logged successfully", data: record });
  } catch (err) {
    if (err.code === "ECONNREFUSED")
      return res.status(500).json({ message: "Instrument Service not reachable" });
    next(err);
  }
};
