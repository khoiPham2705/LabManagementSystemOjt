import dotenv from "dotenv";
import path from "path";


dotenv.config({
  path: path.resolve(process.cwd(), "test-order-service/.env"),
});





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
