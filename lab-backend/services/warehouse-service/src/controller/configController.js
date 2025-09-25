import ConfigData from'../models/Config.js';

// Controller function to post new instrument data
export const postConfigData = async (req, res) => {
    const data = new ConfigData({
        configId: req.body.configIdId,
        description: req.body.description
    });

    try {
        const newData = await data.save();
        res.status(201).json(newData);
    } catch (err) {
        res.status(400).json({ message: err.message });
    }
};