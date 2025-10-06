import express from "express";
import cors from "cors";
import morgan from "morgan";
import cookieParser from "cookie-parser";
import helmet from "helmet";
import instrumentRoutes from './routes/instrument.routes.js';
import configRoutes from "./routes/config.routes.js";

import swaggerUi from "swagger-ui-express";
import swaggerSpec from "./config/swagger.js";
import reagentHistoryRoutes from "./routes/reagentHistory.routes.js";
export const createApp = (clientUrl) => {
  const app = express();

  app.use(helmet());
  app.use(morgan("dev"));
  app.use(express.json());
  app.use(cookieParser());
  app.use(cors({ origin: clientUrl, credentials: true }));

  app.get("/api/health", (req, res) =>
    res.json({ ok: true, service: "Warehouse" })
  );

 
  app.use("/api/config", configRoutes);
  app.use('/api/instrument', instrumentRoutes );
  app.use("/api/reagents/history", reagentHistoryRoutes);
  // Swagger
  app.use("/api/docs", swaggerUi.serve, swaggerUi.setup(swaggerSpec));
  
app.use((err, req, res, next) => {
    if (err instanceof SyntaxError && err.status === 400 && "body" in err) {
      return res.status(400).json({
        message: "Invalid styntax",
      });
    }
    next(err);
  });
  return app;
};
