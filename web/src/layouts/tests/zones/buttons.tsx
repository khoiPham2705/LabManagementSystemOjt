import { Button } from "@components/shared/buttons";

export function ZoneButtons() {
  return (
    <div className="content-wrapper flex aictr jcctr gap-4 coll *:[div]:flex *:[div]:gap-4 **:[button]:w-40">
      <div>
        <Button>Action</Button>
        <Button className="btn-outline">Action</Button>
        <Button className="btn-disabled">Action</Button>
      </div>
      <div>
        <Button className="btn-primary">Primary</Button>
        <Button className="btn-primary btn-soft">Primary</Button>
        <Button className="btn-primary btn-outline">Primary</Button>
        <Button className="btn-primary btn-disabled">Primary</Button>
      </div>
      <div>
        <Button className="btn-warning">Warning</Button>
        <Button className="btn-warning btn-soft">Warning</Button>
        <Button className="btn-warning btn-outline">Warning</Button>
        <Button className="btn-warning btn-disabled">Warning</Button>
      </div>
      <div>
        <Button className="btn-error">Error</Button>
        <Button className="btn-error btn-soft">Error</Button>
        <Button className="btn-error btn-outline">Error</Button>
        <Button className="btn-error btn-disabled">Error</Button>
      </div>
      <div>
        <Button className="btn-success">Success</Button>
        <Button className="btn-success btn-soft">Success</Button>
        <Button className="btn-success btn-outline">Success</Button>
        <Button className="btn-success btn-disabled">Success</Button>
      </div>
    </div>
  );
}
