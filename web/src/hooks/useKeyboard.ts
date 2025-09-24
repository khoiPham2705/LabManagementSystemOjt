import { useEffect, useRef } from "react";

export default function useKeyboardSignals(
  keybindCallback: Record<string, () => void> = {},
  target?: HTMLElement | null
) {
  const ctrlKey = useRef(false);
  const shiftKey = useRef(false);
  const key = useRef("");

  const setIsCtrl = (c = false) => (ctrlKey.current = c);
  const setIsShift = (c = false) => (shiftKey.current = c);
  const setKey = (c = "") => (key.current = c);

  function getKeyboardEvent(e: Event): KeyboardEvent | 0 {
    if (e instanceof KeyboardEvent) {
      return e;
    }

    return 0;
  }

  function getKeyEvent(e: Event) {
    const event = getKeyboardEvent(e);
    if (event === 0) return;

    //? Experimental
    event.stopImmediatePropagation();
    return event;
  }

  function handleKey(event: KeyboardEvent) {
    setIsCtrl(event.ctrlKey);
    setIsShift(event.shiftKey);
    setKey(event.key);
  }

  function handleKeyUp(e: Event) {
    const event = getKeyEvent(e);
    if (!event) return;

    handleKey(event);
  }

  function handleKeyDown(e: Event) {
    const event = getKeyEvent(e);
    if (!event) return;

    handleKey(event);

    const keys = [];
    if (!["Control", "Shift"].includes(event.key)) {
      keys.unshift(event.key);
    }

    if (event.shiftKey) keys.unshift("Shift");
    if (event.ctrlKey) keys.unshift("Ctrl");

    const signature = keys.join("+").toLowerCase();
    // console.log("Keydown, signature:", signature);

    if (keybindCallback[signature]) {
      console.log("Callback for signature found!");
      keybindCallback[signature]();
    }
  }

  useEffect(() => {
    // console.log("Target list or keybind list is modified, refreshing!");

    const list: any[] = [document, window];
    if (target) list.push(target);

    const events = [
      { name: "keydown", handler: handleKeyDown },
      { name: "keyup", handler: handleKeyUp },
      { name: "blur", handler: handleKeyUp },
    ];

    events.forEach((ev) => {
      list.forEach((t) => t.addEventListener(ev.name, ev.handler));
    });

    return () => {
      events.forEach((ev) => {
        list.forEach((t) => t.removeEventListener(ev.name, ev.handler));
      });
    };
  }, [target, keybindCallback]);

  return {
    ctrlKey: () => ctrlKey.current,
    shiftKey: () => shiftKey.current,
    key: () => key.current,
  };
}
