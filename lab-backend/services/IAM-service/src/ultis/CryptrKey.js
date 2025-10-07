import { decrypt } from "dotenv";

export function getCryptor(expiresAfterSecond = 3) {
  const keyFixed = process.env.CRYPT_KEY || "KEY_FIXED";
  const keyRotation = Math.floor(new Date().getTime()).toString();

  const key = `${keyFixed}@${keyRotation}`;
  //   console.log("EK:", expiresAfterSecond, key);

  return {
    key,
    encrypt(str) {
      return btoa(str);
      return (
        btoa(`${str}@${key}`).slice(0, -1).split("").reverse().join("") + "="
      );
    },
    decrypt(raw = "") {
      return atob(raw);
      const str = atob(raw.slice(0, -1).split("").reverse().join("") + "=");
      const [pass, fixed, rotate] = str.split("@");

      if (keyFixed !== fixed) {
        throw new Error("$F_INVALID");
      }

      const diff = new Date().getTime() - parseInt(rotate);

      if (diff <= 0 || diff > expiresAfterSecond * 1000) {
        throw new Error("$R_INVALID");
      }

      return pass;
    },
  };
}
