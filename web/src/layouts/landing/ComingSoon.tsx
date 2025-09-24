const img_urls = ["account_list.jpg", "role_settings.jpg", "instr_model_list.jpg"];

const ImgProps = (index = 0) => {
  return {
    className: "outline-1 outline-white/40 rounded-2xl brightness-70 z-0",
    src: "/preview/" + img_urls[index],
  };
};

export default function ComingSoonPanel() {
  return (
    <div className="content-wrapper flex aictr jcctr coll sliding-bg">
      <Introduction />

      <div className="h-16">
        <i className="text-white/50 text-sm">
          Draft Design - Content and Layout are subjected to changes.
        </i>
      </div>

      <div className="flex aictr coll gap-4 h-[45vh]">
        <PreviewSlideshow />
      </div>
    </div>
  );
}

function Introduction() {
  return (
    <div className="flex coll aictr jcctr gap-4 py-12">
      <img src="/logo-icon-text.svg" width={252} />

      <div className="text-2xl font-medium">
        Laboratory management made{" "}
        <span className="text-[#6998fd] font-extrabold">simple</span>. Coming Soon!
      </div>

      <div className="text-lg">
        Presented by React, built with ExpressJS, powered by MongoDB
      </div>
    </div>
  );
}

function PreviewSlideshow() {
  return (
    <div className="whitespace-nowrap flex jcctr h-full">
      <img {...ImgProps(0)} />

      <img
        {...ImgProps(1)}
        style={{ transform: "scale(1.1)", filter: "brightness(1)", zIndex: 1 }}
      />

      <img {...ImgProps(2)} />
    </div>
  );
}
