// lab-backend/config/swagger.js
import swaggerJsdoc from "swagger-jsdoc";

const options = {
  definition: {
    openapi: "3.0.0",
    info: {
      title: "Laboratory Management API",
      version: "2.0.0",
      description: "API docs for all lab services",
    },
    servers: [
      {
        url: `http://localhost:${process.env.PORT || 5002}/api`,
      },
    ],
  },

  apis: ["./test-order-service/src/routes/*.js"],

};

const swaggerSpec = swaggerJsdoc(options);

console.log("Swagger scanning:", options.apis);

export default swaggerSpec;

