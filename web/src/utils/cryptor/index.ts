const keyFixed = import.meta.env.VITE_CRYPT_KEY || "KEY_FIXED";

export async function getEncryptor(_expiresAfterSecond = 3) {
  const keyRotation = Math.floor(new Date().getTime()).toString();

  const key = `${keyFixed}@${keyRotation}`;

  return {
    encrypt(str: string) {
      return btoa(str);
      return btoa(`${str}@${key}`).slice(0, -1).split("").reverse().join("") + "=";
    },
  };
}
