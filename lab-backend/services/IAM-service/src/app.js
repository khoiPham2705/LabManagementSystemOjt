<<<<<<< HEAD
import express from "express";
import cors from "cors";
import morgan from "morgan";
import cookieParser from "cookie-parser";
import authRoutes from "./routes/auth.routes.js";
import helmet from "helmet";
import { errorHandler, notFoundHandler } from "./middlewares/errorHandler.js";
=======
import express from 'express';
import cors from 'cors';
import morgan from 'morgan';
import cookieParser from 'cookie-parser';
import authRoutes from './routes/auth.routes.js'
import helmet from 'helmet';
import swaggerSpec from "./config/swagger.js";
import swaggerUi from "swagger-ui-express";
import { errorHandler, notFoundHandler } from './middlewares/errorHandler.js';


>>>>>>> b32c0164aa53091cc3b456b68f53e4862216d054

export const createApp = (clientUrl) => {
  const app = express();

  app.set("trust proxy", 1); // <-- thêm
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

<<<<<<< HEAD
  app.get("/api/health", (req, res) =>
    res.json({ ok: true, time: new Date() })
  );
  app.use("/api/auth", authRoutes);

  app.use(notFoundHandler);
  app.use(errorHandler);
=======
  app.get('/api/health', (req, res) => res.json({ ok: true, time: new Date() }));
  app.use('/api/auth', authRoutes);
  app.use("/api/docs", swaggerUi.serve, swaggerUi.setup(swaggerSpec));
  app.use(notFoundHandler);
  app.use(errorHandler);

>>>>>>> b32c0164aa53091cc3b456b68f53e4862216d054
  return app;
};
