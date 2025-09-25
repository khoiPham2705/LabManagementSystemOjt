import express from "express";
import patientRoutes from "./src/routes/patient.routes.js";

const app = express();
app.use(express.json());

// Routes
app.use("/api/patients", patientRoutes);

// Start server
const PORT = 5000;
app.listen(PORT, () => {
  console.log(`🚀 Server running on http://localhost:${PORT}`);
});
