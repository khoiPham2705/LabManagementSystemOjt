const express = require('express');
const mongoose = require('mongoose');
const bodyParser = require('body-parser');
const warehouseRoutes = require('./routes/warehouseRoutes');
require('dotenv').config(); // Load environment variables

const app = express();
const port = process.env.PORT || 3001; // Use port from .env or default

// Middleware
app.use(bodyParser.json());

// MongoDB connection
mongoose.connect(process.env.MONGO_URL, { useNewUrlParser: true, useUnifiedTopology: true })
    .then(() => console.log('MongoDB connected for Warehouse Service'))
    .catch(err => console.error(err));

// Use routes
app.use('/api/warehouse', warehouseRoutes);

// Start the server
app.listen(port, () => {
    console.log(`Warehouse Service listening on port ${port}`);
});