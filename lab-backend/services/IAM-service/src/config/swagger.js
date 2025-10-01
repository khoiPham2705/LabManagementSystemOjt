import swaggerJsdoc from "swagger-jsdoc";

const options = {
  definition: {
    openapi: "3.0.0",
    info: {
      title: "Laboratory Management API",
      version: "2.0.0",
      description: "API docs for IAM service",
    },
    servers: [
      {
        url: "http://localhost:5000/api", 
      },
    ],
  },

 apis: ["./IAM-service/src/routes/*.js"],
};

const swaggerSpec = swaggerJsdoc(options);

console.log("Swagger scanning:", options.apis);

export default swaggerSpec;
