import { StrictMode } from "react";
import { createRoot } from "react-dom/client";

import { AppWrapper } from "./app/index";

import "./styles/index.css";
import "./styles/theme.css";

import "./styles/fonts.css";
import "./styles/utilities.css";
import "./styles/keyframes.css";

import AppProviderWrapper from "app/providers.tsx";

createRoot(document.getElementById("root")!).render(
  <StrictMode>
    <AppProviderWrapper>
      <AppWrapper />
    </AppProviderWrapper>
  </StrictMode>
);
