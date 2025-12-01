export interface I_ConfigEvents<T> {
  value: T;
}

export interface I_ConfigEventEmitter<T, D = I_ConfigEvents<T>> {
  on<E extends keyof D>(event: E, listener: (v: D[E]) => void): void;
  off<E extends keyof D>(event: E, listener: (v: D[E]) => void): void;
  emit<E extends keyof D>(event: E, value: D[E]): void;
}

export interface I_Configuration<T> extends I_ConfigEventEmitter<T> {
  name: string;
  description: string;
  icon: string;

  getValue(): T;
  setValue(value: T): void;

  getCurrent(): T_OptionProps<T> | null;

  getDefault(): T;
  setDefault(value: T): void;

  normalize(v: string): string;

  reset(): void;

  getOptions(): T_OptionProps<T>[];
}

export type T_OptionProps<T> = {
  value: T;
  name: string;
  sub?: string;
};

export type T_ConfigProps<T> = {
  defaultValue: T;
  value?: T;
  options?: T_OptionProps<T>[];

  name?: string;
  description?: string;
  icon?: string;
};

export interface I_SettingsProvider<K extends string, V = string> {
  configs: Record<K, I_Configuration<V>>;

  get(name: string): I_Configuration<V> | undefined;

  getAll(): { name: string; config: I_Configuration<V> }[];

  has(name: string): boolean;

  set(name: string, config: I_Configuration<V>): void;

  resetAll(): void;
}
