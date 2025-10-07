const readline = require("readline");

const rl = readline.createInterface({
  input: process.stdin,
  output: process.stdout,
});

const askQuestion = (question) => {
  return new Promise((resolve) => {
    rl.question(question, (answer) => {
      resolve(answer);
    });
  });
};

const VITE_CRYPT_KEY =
  "8dbe36a37bd9dad014111c1edd8808cd4cd604a2a8443efd5dacacd85f30a84e";

function getEncryptor(_expiresAfterSecond = 3) {
  const keyRotation = Math.floor(new Date().getTime()).toString();

  const key = `${VITE_CRYPT_KEY}@${keyRotation}`;

  return {
    encrypt(str) {
      return (
        // btoa(`${str}@${key}`).slice(0, -1).split("").reverse().join("") + "="
        str
      );
    },
  };
}

async function getToken(email, password) {
  const encryptor = getEncryptor(5);
  const encodedPassword = encryptor.encrypt(password);

  let url = "http://localhost:5000/api/auth/login";

  let options = {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
      // "User-Agent": "Insomnia/2023.5.7",
    },
    body: `{"email":"${email}","password":"${encodedPassword}"}`,
  };

  const res = await fetch(url, options);
  const data = await res.json();

  if (res.status > 299 || res.status < 200) {
    throw new Error(JSON.stringify(data, null, 4));
  }

  data.token = res.headers.get("set-cookie")?.split("token=")[1];

  return data;
}

(async () => {
    rl.close();
  const EMAIL = "thong@gmail.com"; //(await askQuestion("Email: ")).trim();
  const PASSWORD = "P@ssw0rd!" // (await askQuestion("Password: ")).trim();

  console.log("\n\nFetching access token . . .");
  const data = await getToken(EMAIL, PASSWORD);

  console.log("Fetch complete!\n");

  console.log("Fullname:", data.user.fullName);
  console.log("Email:", data.user.email);

  console.log("\n=== TOKEN ===\n\n");

  console.log(data.token);

  console.log("\n\n=== TOKEN ===");
})();