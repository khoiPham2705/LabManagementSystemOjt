import { Icon } from "@components/icons/google";
import { Button } from "@components/shared/buttons";

import useNav from "@hooks/use-nav";
import { useAppData } from "@services/data/context";

export default function NotAuthorized() {
  const { auth } = useAppData();

  const navigate = useNav();

  const handleGoBack = () => {
    navigate(-1);
  };

  const handleGoHome = () => {
    navigate("/");
  };

  return (
    <div className="content-wrapper gap-8 flex-row aictr spevl">
      <div className="flex coll aictr jcctr flex-1">
        <div className="bg-base-200 rounded-box shadow-xl p-8 text-center w-120">
          <div className="flex jcctr mb-6">
            <div className="bg-error text-error-content rounded-full p-8">
              <Icon name="lock" size={30} />
            </div>
          </div>

          <h1 className="text-3xl font-bold mb-4">Access Denied</h1>

          <div className="opacity-65 mb-6 leading-relaxed">
            You don't have permission to view this page. This resource requires specific privileges
            that your account doesn't currently have.
          </div>

          <div className="bg-info/25 card p-4 mb-6">
            <div className="text-sm">
              If you believe you should have access to this page, please contact your system
              administrator.
            </div>
          </div>

          <div className="space-y-3 *:btn *:btn-block *:btn-soft *:h-12 *:spbtw">
            <Button onClick={handleGoBack} icon="arrow_back">
              Go Back
            </Button>

            <Button onClick={handleGoHome} icon="home">
              Go to Dashboard
            </Button>
          </div>
        </div>
      </div>

      <div className="flex-1 aspect-square flex coll aictr jcctr">
        <img
          src="https://www.mongodb.com/assets/images/404/sadface.gif"
          className="w-full aspect-square max-w-128"
        />

        <div className="tactr text-sm text-base-content/65">
          Need help? Contact your administrator for assistance.
        </div>
      </div>
    </div>
  );
}
