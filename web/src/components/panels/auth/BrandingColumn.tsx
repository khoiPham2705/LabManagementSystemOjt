import { Icon } from "@components/icons/google";
import { DynamicTextLogo } from "@components/shared/logos";

export default function BrandingColumn() {
  return (
    <div className="w-full h-full flex coll jcctr gap-16 py-8 bg-100">
      <div className="flex spbtw aictr">
        <div className="bg-cover aspect-square text-primary!">
          <Icon name="biotech" size={90} />
        </div>

        <div className="flex coll aiend">
          <DynamicTextLogo width={160} />
          <div className="text-lg text-right">Laboratory Management System</div>
        </div>
      </div>

      <div
        style={{
          backgroundImage: "url('preview/stock_lab.png')",
        }}
        className="w-full flex-1 rounded-field"
      ></div>

      <div className="text-base-content text-center text-sm">
        © Copyright 2025 │ Laboratory Corporation Ltd. - All Right Reserved
      </div>
    </div>
  );
}
