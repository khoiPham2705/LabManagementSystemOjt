import { Icon } from "@components/icons/google";
import { AppHeader } from "@utils/header";

type T_Props = {
  title?: string;
  description?: string;
  icon?: string;
};

export default function BuidlingInProgressPanel(props: T_Props) {
  const {
    title = "Under Construction",
    description = "This page is under construction",
    icon = "construction",
  } = props;

  return (
    <div className="content-wrapper coll aictr jcctr bg-base-100 gap-8">
      <AppHeader title={title} description={description} icon={icon} />

      <div>
        <Icon name="construction" size={200} />
        <Icon name="schedule" className="float-end -ml-10" size={40} />
      </div>

      <div className="tactr">
        <div className="text-xl font-semibold mb-4">This page is under construction</div>
        <div>We will try our best to finish it as soon as possible</div>
        <div>Thank you for your patience!</div>
      </div>
    </div>
  );
}
