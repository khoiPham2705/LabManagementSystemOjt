import { EventEmitter } from "events";
import type {
  I_ConfigEvents,
  I_Configuration,
  I_SettingsProvider,
  T_ConfigProps,
  T_OptionProps,
} from "./type";

export class StringConfig implements I_Configuration<string> {
  name: string;
  description: string;
  icon: string;

  emitter = new EventEmitter();

  private __options: T_OptionProps<string>[] = [];

  getOptions() {
    return this.__options;
  }

  getValues() {
    return this.__options.map((o) => o.value);
  }

  getCurrent(): T_OptionProps<string> | null {
    return this.__options.find((o) => o.value === this.__value) ?? null;
  }

  normalize(v: string) {
    if (!this.getValues().includes(v)) {
      return this.__default;
    }

    return v;
  }

  private __default: string = "";
  getDefault(): string {
    return this.__default;
  }
  setDefault(value: string): void {
    this.__default = value;
  }

  private __value: string = "";
  getValue(): string {
    return this.__value;
  }
  setValue(v: string): void {
    v = this.normalize(v);

    this.__value = v;
    this.emit("value", v);
  }

  reset(): void {
    this.setValue(this.__default);
  }

  constructor(props: T_ConfigProps<string>) {
    this.__default = props.defaultValue;
    this.__options = props.options ?? [];
    this.__value = props.value ?? props.defaultValue;

    this.name = props.name || "Unnamed Settings";
    this.description = props.description || "No description provided";
    this.icon = props.icon || "";
  }

  emit<E extends "value">(event: E, value: I_ConfigEvents<string>[E]): void {
    this.emitter.emit(event, value);
  }

  on<E extends "value">(event: E, listener: (v: I_ConfigEvents<string>[E]) => void): void {
    this.emitter.on(event, listener);

    //* Announcing the presence
    // this.emit("value", this.__value);
  }

  off<E extends "value">(event: E, listener: (v: I_ConfigEvents<string>[E]) => void): void {
    this.emitter.off(event, listener);
  }
}

export class SettingsProvider implements I_SettingsProvider<string, string> {
  configs: Record<string, I_Configuration<string>> = {};
  emitter = new EventEmitter();

  getAll(): { name: string; config: I_Configuration<string> }[] {
    return Object.keys(this.configs).map((confName) => {
      return { name: confName, config: this.get(confName) };
    });
  }

  has(name: string): boolean {
    return Object.hasOwn(this.configs, name);
  }

  set(name: string, config: I_Configuration<string>): void {
    if (this.has(name)) {
      throw new Error(`Config name:[${name}] already found!`);
    }

    this.configs[name] = config;

    config.on("value", (v) => this.emitter.emit("change", name, this));
  }

  get(name: string) {
    const opt = this.configs[name];
    return opt;
  }

  resetAll(): void {
    for (const optName in this.configs) {
      this.configs[optName].reset();
    }
  }
}
