import ReagentUsageHistory from "../models/ReagentUsageHistory.js";
import Instrument from "../models/InstrumentData.js";
import reagentClient from "../clients/instrumentClient.js";

export const createReagentUsage = async (req, res, next) => {
  try {
    const { reagentId, instrumentId, action, quantityUsed, unitOfMeasure, performedBy } = req.body;

    const instrument = await Instrument.findById(instrumentId);
    if (!instrument) return res.status(404).json({ message: "Instrument not found" });

    const { data: reagent } = await reagentClient.get(`/reagents/${reagentId}`);
    if (!reagent) return res.status(404).json({ message: "Reagent not found in Instrument Service" });

    const record = await ReagentUsageHistory.create({
      reagentId,
      instrumentId,
      reagentInfo: {
        name: reagent.name,
        catalogNumber: reagent.catalogNumber,
        manufacturer: reagent.manufacturer,
      },
      action,
      quantityUsed,
      unitOfMeasure,
      performedBy,
    });

    res.status(201).json({ message: "Reagent usage logged successfully", data: record });
  } catch (err) {
    if (err.code === "ECONNREFUSED")
      return res.status(500).json({ message: "Instrument Service not reachable" });
    next(err);
  }
};
