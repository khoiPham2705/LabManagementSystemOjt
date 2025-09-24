export default function SidebarLogos() {
  return (
    <>
      <div className="p-5 flex gap-3 coll mt-2 big-logo">
        <img src="/logo-icon-text.svg" width={140} />
        <div className="text-sm text-base-content/60">Laboratory Management System</div>
      </div>
      <div className="p-2 mt-3 small-logo">
        <img src="/logo-icon.svg" width={50} />
      </div>
    </>
  );
}
