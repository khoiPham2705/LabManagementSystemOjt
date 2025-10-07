import swaggerJsdoc from "swagger-jsdoc";

const options = {
  definition: {
    openapi: "3.0.0",
    info: {
      title: "Warehouse Service API",
      version: "1.0.0",
      description: "API documentation for Warehouse Service",
    },
    servers: [{ url: "http://localhost:3031/api" }], // adjust port
  },
  apis: ["./warehouse-service/src/routes/*.js", "./warehouse-service/src/config/swagger.schema.js"],
  
};

const swaggerSpec = swaggerJsdoc(options);

export default swaggerSpec;
