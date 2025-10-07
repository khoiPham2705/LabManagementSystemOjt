export function importFont(name: string) {
  const oldLink = document.getElementById("font-link");
  oldLink?.remove();

  const link = document.createElement("link");
  link.rel = "stylesheet";
  link.href = `https://fonts.googleapis.com/css?family=${name}`;
  link.id = "font-link";

  document.head.appendChild(link);
}
