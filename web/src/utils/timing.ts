export function sleep(time = 2000) {
  time = Math.max(0, Math.min(1e9, time));

  return new Promise((res) => {
    setTimeout(res, time);
  });
}
