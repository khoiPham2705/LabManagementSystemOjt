export default function LoadingPanel() {
  return (
    <div className="w-full h-full flex aictr jcctr coll gap-16">
      <div className="loading loading-spinner loading-xl scale-150"></div>
      Hang on tight! Fetching your data!
    </div>
  );
}
