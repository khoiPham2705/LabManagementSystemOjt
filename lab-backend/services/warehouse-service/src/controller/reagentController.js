import ReagentData from'../models/Reagent.js';

// Controller function to post new instrument data
export const postReagentData = async (req, res) => {
    const data = new ReagentData({
        reagentId: req.body.reagentId,
        name: req.body.name,
        catalogNumber: req.body.catalogNumber,
        manufacturer: req.body.manufacturer
    });

    try {
        const newData = await data.save();
        res.status(201).json(newData);
    } catch (err) {
        res.status(400).json({ message: err.message });
    }
};