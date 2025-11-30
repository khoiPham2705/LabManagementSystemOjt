import { createStringConfigs } from "@services/settings/utils";

const AppSettings = createStringConfigs({
  display_language: {
    icon: "language",
    name: "Language",
    description: "Select the display language for the application",
    options: [
      { name: "English", sub: "Default", value: "en" },
      // { name: "Vietnamese", sub: "Tiếng Việt", value: "vi" },
    ],
    defaultValue: "en",
  },
  display_time_zone: {
    icon: "access_time",
    name: "Time Zone",
    description: "Set the preferred timezone for displaying dates and times",
    defaultValue: "+0700",
    options: [
      {
        name: "Baker Island",
        sub: "UTC-12",
        value: "-1200",
      },
      {
        name: "Pago Pago",
        sub: "UTC-11",
        value: "-1100",
      },
      {
        name: "Honolulu",
        sub: "UTC-10",
        value: "-1000",
      },
      {
        name: "Anchorage",
        sub: "UTC-09",
        value: "-0900",
      },
      {
        name: "Los Angeles",
        sub: "UTC-08",
        value: "-0800",
      },
      {
        name: "Denver",
        sub: "UTC-07",
        value: "-0700",
      },
      {
        name: "Chicago",
        sub: "UTC-06",
        value: "-0600",
      },
      {
        name: "New York",
        sub: "UTC-05",
        value: "-0500",
      },
      {
        name: "Santiago",
        sub: "UTC-04",
        value: "-0400",
      },
      {
        name: "Buenos Aires",
        sub: "UTC-03",
        value: "-0300",
      },
      {
        name: "South Georgia",
        sub: "UTC-02",
        value: "-0200",
      },
      {
        name: "Azores",
        sub: "UTC-01",
        value: "-0100",
      },
      {
        name: "London",
        sub: "GMT",
        value: "+0000",
      },
      {
        name: "Berlin",
        sub: "UTC+01",
        value: "+0100",
      },
      {
        name: "Athens",
        sub: "UTC+02",
        value: "+0200",
      },
      {
        name: "Moscow",
        sub: "UTC+03",
        value: "+0300",
      },
      {
        name: "Dubai",
        sub: "UTC+04",
        value: "+0400",
      },
      {
        name: "Karachi",
        sub: "UTC+05",
        value: "+0500",
      },
      {
        name: "Dhaka",
        sub: "UTC+06",
        value: "+0600",
      },
      {
        name: "Bangkok / Ha Noi",
        sub: "UTC+07",
        value: "+0700",
      },
      {
        name: "Beijing / Singapore",
        sub: "UTC+08",
        value: "+0800",
      },
      {
        name: "Tokyo / Seoul",
        sub: "UTC+09",
        value: "+0900",
      },
      {
        name: "Sydney",
        sub: "UTC+10",
        value: "+1000",
      },
      {
        name: "Nouméa",
        sub: "UTC+11",
        value: "+1100",
      },
      {
        name: "Auckland",
        sub: "UTC+12",
        value: "+1200",
      },
    ],
  },
  app_theme: {
    icon: "brush",
    name: "Theme",
    description: "Choose between light, dark, or system default theme",
    options: [
      { name: "Default Dark", value: "lab-dark", sub: "Dark" },
      { name: "Default Light", value: "lab-light", sub: "Light" },
      { name: "Swift", value: "modern-light", sub: "Light" },
      { name: "Espresso", value: "coffee-dark", sub: "Dark" },
      { name: "Natural", value: "nature-light", sub: "Light" },
      { name: "Github (Dark)", value: "github-dark", sub: "Dark" },
    ],
    defaultValue: "lab-dark",
  },
  font_family: {
    icon: "brand_family",
    name: "Font Family",
    description: "Font family for the interface",
    options: [
      { name: "System's Default", value: "var(--font-default)", sub: "System" },
      { name: "Poppins", value: "Poppins", sub: "Sans-serif" },
      { name: "Google Sans", value: "Google Sans", sub: "Sans-serif" },
      { name: "Lexend", value: "Lexend", sub: "Sans-serif" },
      { name: "Merriweather", value: "Merriweather", sub: "Serif" },
      { name: "Segoe UI", value: "Segoe UI", sub: "Serif" },
      { name: "JetBrains Mono", value: "JetBrains Mono", sub: "Monospace" },
      { name: "Consolas", value: "Consolas", sub: "Monospace" },
      { name: "Cascadia Code", value: "Cascadia Code", sub: "Monospace" },
      { name: "IBM Plex Mono", value: "IBM Plex Mono", sub: "Monospace" },
      { name: "Wingdings", value: "Wingdings", sub: "Cryptic" },
    ],
    defaultValue: "Poppins",
  },
  font_size: {
    icon: "text_fields",
    name: "Font Size",
    description: "Font size for the interface",
    options: [
      { name: "Small", value: "12px", sub: "12px" },
      { name: "Default", value: "14px", sub: "14px" },
      { name: "Large", value: "16px", sub: "16px" },
      { name: "Huge", value: "18px", sub: "18px" },
    ],
    defaultValue: "14px",
  },
  app_scaling: {
    icon: "zoom_in",
    name: "App Scalling",
    description: "App viewing scale",
    options: [
      { name: "80%", value: "0.8" },
      { name: "90%", value: "0.9" },
      { name: "100%", value: "1", sub: "Default" },
      { name: "110%", value: "1.1" },
      { name: "125%", value: "1.25" },
      { name: "150%", value: "1.5" },
    ],
    defaultValue: "1",
  },
  sidebar_style: {
    icon: "side_navigation",
    name: "Sidebar style",
    description: "Control how the sidebar looks",
    options: [
      { name: "Full", sub: "Full sidebar", value: "full" },
      { name: "Mini", sub: "Collapsed sidebar", value: "mini" },
    ],
    defaultValue: "full",
  },
  // toggle_notification: {
  //   icon: "notification_settings",
  //   name: "Notifications",
  //   description: "Enable or disable application notifications",
  //   options: [
  //     { name: "True", value: "true" },
  //     { name: "False", value: "false" },
  //   ],
  //   defaultValue: "true",
  //   value: "true",
  // },
});

export default AppSettings;
