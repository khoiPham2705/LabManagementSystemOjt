const express = require("express");

const app = express();


app.get("/", (_req, res) => {
    res.send({ message: "Hello, World!", status: 200});
})

app.listen(3030, () => {
    console.log("Server is open on port 3030");
});