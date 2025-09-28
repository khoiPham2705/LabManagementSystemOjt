export default function BuidlingInProgressPanel() {
  return (
    <div className="content-wrapper coll aictr jcctr bg-base-100 gap-8">
      {/* invert-93 brightness-116 */}
      <img src="preview/in_construct.jpg" className="max-w-3/8 max-h-1/2" />

      <div className="tactr">
        <div className="text-xl font-semibold mb-4">This page is under construction</div>
        <div>We will try our best to finish it as soon as possible</div>
        <div>Thank you for your patience!</div>
      </div>
    </div>
  );
}
