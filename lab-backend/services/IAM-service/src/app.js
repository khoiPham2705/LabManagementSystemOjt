import express from "express";
import cors from "cors";
import morgan from "morgan";
import cookieParser from "cookie-parser";
import authRoutes from "./routes/auth.routes.js";
import roleRoutes from "./routes/role.routes.js";
import privilegeRoutes from "./routes/privilege.routes.js";
import helmet from "helmet";
import swaggerSpec from "./config/swagger.js";
import swaggerUi from "swagger-ui-express";
import { errorHandler, notFoundHandler } from "./middlewares/errorHandler.js";

export const createApp = (clientUrl) => {
  const app = express();

  app.set("trust proxy", 1);
  app.use(
    helmet({
      crossOriginOpenerPolicy: { policy: "same-origin-allow-popups" },
      crossOriginEmbedderPolicy: false,
    })
  );
  app.use(morgan("dev"));
  app.use(express.json());
  app.use(cookieParser());

  app.use(
    cors({
      origin: [clientUrl], // FE origin
      credentials: true, // cho phép gửi cookie
    })
  );

  app.get("/api/health", (req, res) =>
    res.json({ ok: true, time: new Date() })
  );
  app.use("/api/role", roleRoutes);
  app.use("/api/privilege", privilegeRoutes);
  app.use("/api/auth", authRoutes);
  app.use("/api/docs", swaggerUi.serve, swaggerUi.setup(swaggerSpec));
  app.use(notFoundHandler);
  app.use(errorHandler);

  return app;
};
