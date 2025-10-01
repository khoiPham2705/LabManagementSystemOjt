const EMAIL_REGEX =
  /^(([^<>()[\]\\.,;:\s@"]+(\.[^<>()[\]\\.,;:\s@"]+)*)|.(".+"))@((\[[0-9]{1,3}\.[0-9]{1,3}\.[0-9]{1,3}\.[0-9]{1,3}\])|(([a-zA-Z\-0-9]+\.)+[a-zA-Z]{2,}))$/;

export function validateEmail(value: string) {
  if (!value) {
    return "Email is required";
  }

  const validEmail = String(value).toLowerCase().match(EMAIL_REGEX);

  if (!validEmail) {
    return "Email is invalid";
  }
}

export function validatePassword(value: string) {
  if (!value.length) {
    return "Password is required";
  }
}
