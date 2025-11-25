import { useEffect, useState } from "react";

import { Icon } from "@components/icons/google";
import { Button } from "@components/shared/buttons";

import { copyToClipboard } from "@utils/clipboards";
import { useRouteError } from "@utils/routes";

export default function RouteErrorPanel() {
  const { error, loadData: reload, timestamp } = useRouteError();

  const [showMore, setShowMore] = useState(false);

  let message = "An unknown error has occured!";

  if ("message" in error) {
    message = "Message: " + error.message;
  }

  let stack = message;

  if ("stack" in error) {
    stack = JSON.stringify(error, null, 4);
  }

  function copyStack() {
    copyToClipboard(stack).catch(() => alert("Cannot copy to clipboard!"));
  }
  function toggle() {
    setShowMore((c) => !c);
  }

  useEffect(() => setShowMore(false), [timestamp]);

  return (
    <div className="w-full h-full flex aictr jcctr coll gap-16 animate-fade-in">
      {showMore || (
        <div className="flex coll gap-8">
          <Icon name="error" size="5rem" />
          <div className="flex aictr coll gap-2">
            <div className="text-xl">An error has occured</div>
            <div>We are sorry for the inconvenience! Please try again later!</div>
          </div>
        </div>
      )}

      <div className="flex aictr coll gap-4 w-full">
        <div className="text-base-content/50">
          Timestamp: {timestamp.toLocaleString()}
        </div>
        <div className="py-4 px-8 rounded-field shadow-xl bg-base-200 max-w-8/10 max-h-120 flex-1 overflow-y-auto">
          <pre
            className="w-full text-ellipsis overflow-hidden"
            style={{ whiteSpace: showMore ? "pre-wrap" : "nowrap" }}
          >
            {showMore ? stack : message}
          </pre>
        </div>
        <div className="link link-hover" onClick={toggle}>
          {showMore ? (
            <span> Show less</span>
          ) : (
            <span> Show more (+{stack.split("\n").length} more lines)</span>
          )}
        </div>
      </div>

      <div className="*:px-5 *:py-3 flex gap-4">
        <Button className="btn-primary" onClick={() => reload(false)}>
          <Icon name="refresh" />
          Reload Page
        </Button>

        <Button className="btn-soft border-2 border-base-300" onClick={copyStack}>
          <Icon name="terminal" />
          Copy stack trace
        </Button>
      </div>
    </div>
  );
}
