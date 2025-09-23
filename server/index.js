const express = require("express");

const app = express();
port = 3030;

app.get("/", (_req, res) => {
    res.send({ message: "Hello, World!", status: 200});
})

app.listen(port, () => {
    console.log(`API listening at http://localhost:${port}`);
});