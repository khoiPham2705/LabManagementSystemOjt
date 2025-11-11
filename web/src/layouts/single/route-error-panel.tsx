import { Icon } from "@components/icons/google";
import { Button } from "@components/shared/buttons";

import { copyToClipboard } from "@utils/clipboards";
import { useRouteError } from "@utils/routes";

export default function RouteErrorPanel() {
  const { error, loadData: reload, timestamp } = useRouteError();

  let message = "An unknown error has occured!";

  if ("message" in error) {
    message = "Message: " + error.message;
  }

  let stack = message;

  if ("stack" in error) {
    stack = error.stack;
  }

  function copyStack() {
    copyToClipboard(stack).catch(() => alert("Cannot copy to clipboard!"));
  }

  return (
    <div className="w-full h-full flex aictr jcctr coll gap-16 animate-fade-in">
      <div className="flex coll gap-8">
        <Icon name="error" size="5rem" />
        <div className="flex aictr coll gap-2">
          <div className="text-xl">An error has occured</div>
          <div>We are sorry for the inconvenience! Please try again later!</div>
        </div>
      </div>

      <div className="flex aictr coll gap-4 w-full">
        <div className="text-md bg-base-300 py-4 px-8 rounded-field max-w-7/10 overflow-hidden">
          <pre className="w-full whitespace-nowrap text-ellipsis overflow-hidden">
            {message} (+{stack.split("\n").length} more lines)
          </pre>
        </div>
        <div className="text-base-content/50">
          Timestamp: {timestamp.toLocaleString()}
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
