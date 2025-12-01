import { Icon } from "@components/icons/google";

interface TestOrderStepsListProps {
  currentStep?: number;
  completedSteps?: number[];
  onStepClick?: (step: number) => void;
  showProgress?: boolean;
}

const steps = [
  {
    number: 1,
    title: "Select Test Catalogue/Type",
    description: "Choose the type of test to perform",
    icon: "science",
  },
  {
    number: 2,
    title: "Select an Instrument",
    description: "Choose the instrument for analysis",
    icon: "precision_manufacturing",
  },
  {
    number: 3,
    title: "Select a Reagent",
    description: "Choose the reagent to be used",
    icon: "water_drop",
  },
  {
    number: 4,
    title: "Enter Results",
    description: "Input the test result values",
    icon: "edit_note",
  },
  {
    number: 5,
    title: "Submit Results",
    description: "Review and submit the test order",
    icon: "send",
  },
];

export default function TestOrderStepsList({
  currentStep = 1,
  completedSteps = [],
  onStepClick,
  showProgress = true,
}: TestOrderStepsListProps) {
  const isStepCompleted = (stepNumber: number) => {
    return completedSteps.includes(stepNumber);
  };

  const isStepCurrent = (stepNumber: number) => {
    return currentStep === stepNumber;
  };

  const isStepAccessible = (stepNumber: number) => {
    return stepNumber <= currentStep || isStepCompleted(stepNumber);
  };

  return (
    <div className="card">
      <div className="card-body p-2">
        <h3 className="card-title text-base mb-4">Test Order Submission Steps</h3>

        <ul className="space-y-2">
          {steps.map((step, index) => {
            const isCompleted = isStepCompleted(step.number);
            const isCurrent = isStepCurrent(step.number);
            const isAccessible = isStepAccessible(step.number);
            const isLast = index === steps.length - 1;

            return (
              <li key={step.number}>
                <div
                  className={`flex items-start gap-3 p-3 rounded-lg transition-all duration-200 ${
                    isCurrent
                      ? "bg-primary text-primary-content shadow-sm"
                      : isCompleted
                      ? "bg-success/10 bg-opacity-10"
                      : "bg-base-200"
                  } ${isAccessible && onStepClick ? "cursor-pointer hover:shadow-md" : ""}`}
                  onClick={() => isAccessible && onStepClick?.(step.number)}
                >
                  <div className="relative flex-shrink-0">
                    <div
                      className={`w-10 h-10 rounded-full flex items-center justify-center font-semibold ${
                        isCurrent
                          ? "bg-primary-content text-primary"
                          : isCompleted
                          ? "bg-success text-success-content"
                          : "bg-base-300 text-base-content"
                      }`}
                    >
                      {isCompleted ? <Icon name="check" /> : <span>{step.number}</span>}
                    </div>
                  </div>

                  <div className="flex-1 min-w-0 pt-1">
                    <div className="flex items-center gap-2 mb-1">
                      <Icon name={step.icon} />
                      <h4 className="font-semibold truncate">{step.title}</h4>
                    </div>
                    <p className={`text-sm ${isCurrent ? "opacity-90" : "opacity-70"}`}>
                      {step.description}
                    </p>
                  </div>

                  <div className="flex-shrink-0 pt-2">
                    {isCurrent && !isCompleted && <Icon name="arrow_forward" />}
                  </div>
                </div>
              </li>
            );
          })}
        </ul>

        {showProgress && (
          <div className="mt-4 pt-4 border-t border-base-300">
            <div className="flex items-center justify-between text-sm mb-2">
              <span className="opacity-60">Progress</span>
              <span className="font-semibold">
                {completedSteps.length} of {steps.length} completed
              </span>
            </div>
            <progress
              className="progress progress-success w-full"
              value={completedSteps.length}
              max={steps.length}
            ></progress>
          </div>
        )}
      </div>
    </div>
  );
}
