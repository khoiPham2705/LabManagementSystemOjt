export function removeSpaces(str: string) {
  return str.split(" ").join("");
}

export const DEFAULT_CHARSET =
  "ABCDEFGHIJKLMNOPQRSTUVWXYZ" + "abcdefghijklmnopqrstuvwxyz" + "23456789";

export function randomString(length = 16, charset = DEFAULT_CHARSET): string {
  if (!Number.isInteger(length) || length < 0) {
    throw new TypeError("length must be a non-negative integer");
  }

  if (length === 0) {
    return "";
  }

  if (charset.length === 0) {
    throw new TypeError("charset must contain at least one character");
  }

  const out: string[] = [];

  for (let i = 0; i < length; i++) {
    const idx = Math.floor(Math.random() * charset.length);
    out.push(charset.charAt(idx));
  }

  return out.join("");
}
