import dotenv from "dotenv";
dotenv.config();

console.log("👉 Loaded MONGO_URI =", process.env.MONGO_URI);


import { connectDB } from "./config/db.js";
import { createApp } from "./app.js";

const start = async () => {
  await connectDB(process.env.MONGODB_URI, process.env.DB_NAME);
  const app = createApp(process.env.CLIENT_URL);
  app.listen(process.env.PORT, () => {
    console.log(`🚀 API running at http://localhost:${process.env.PORT}`);
  });
};

start();
