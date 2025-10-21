export type T_AlertBannerProps = {
  message?: string;
  type?: string;
  icon?: string;

  permanent?: boolean;
};

interface I_BannerRemove {
  remove(): void;
}

export interface I_AlertBannerMethods {
  show(props: T_AlertBannerProps): I_BannerRemove;
  close(id: string): void;
  clearAll(): void;
}

export type T_AlertData = {
  data: T_AlertBannerProps;
  id: string;
};

export type T_AlertBannerCtx = { alerts: T_AlertData[] } & I_AlertBannerMethods;
