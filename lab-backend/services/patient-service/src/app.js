import express from 'express';
import cors from 'cors';
import morgan from 'morgan';
import cookieParser from 'cookie-parser';
import patientRoutes from './routes/patient.routes.js';
import medicalRecordRoutes from './routes/medicalRecord.routes.js';
import helmet from 'helmet';
import swaggerUi from "swagger-ui-express";
import swaggerSpec from "./config/swagger.js";




export const createApp = (clientUrl) => {
  const app = express();

  app.set('trust proxy', 1);
  app.use(
    helmet({
      crossOriginOpenerPolicy: { policy: 'same-origin-allow-popups' },
      crossOriginEmbedderPolicy: false,
    }),
  );
  app.use(morgan('dev'));
  app.use(express.json());
  app.use(cookieParser());

  app.use(
    cors({
      origin: [clientUrl || 'http://localhost:5173', 'http://localhost:3000'],
      credentials: true,
    }),
  );

  app.get('/api/health', (req, res) => res.json({ ok: true, time: new Date() }));

  // Mount routes
  app.use("/api/patients", patientRoutes);
  app.use("/api/medical-records", medicalRecordRoutes);

  app.use("/api-docs", swaggerUi.serve, swaggerUi.setup(swaggerSpec));
  return app;
};
