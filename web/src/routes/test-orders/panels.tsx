import { useEffect, useState } from "react";

import SlidePanelHeader from "@components/slide-panels/sp-header";
import MedicalRecordCard from "@components/custom/medical-info-card";
import { AsyncSelect } from "@components/custom/async-select";
import { Select } from "@components/shared/selects";
import { Button } from "@components/shared/buttons";
import { Icon } from "@components/icons/google";
import { useToaster } from "@components/toaster";

import { useAppData } from "@services/data/context";

import type { T_MedicalRecord } from "@services/data/medical-records/type";
import type { T_CatalogueDetails } from "@services/data/test-orders/type";

import { useTestOrderForm } from "./forms";

import { getResError, parseErrorMessage } from "@utils/parsers";
import { useSlidePanel } from "@utils/slide-panel";
import { useRouteData } from "@utils/routes";

export function TestOrderFormPanel() {
  const toaster = useToaster();
  const { patients, medical_records, test_orders, auth } = useAppData();

  const [selectedType, setSelectedType] = useState<string[]>([]);

  const panel = useSlidePanel();
  const route = useRouteData();

  const form = useTestOrderForm({
    async handleSubmit({ patientCode, medicalRecordCode }) {
      if (!auth.user) return;

      try {
        await test_orders.createTestOrder({
          patientCode,
          medicalRecordCode,
          testTypes: selectedType,
          runBy: auth.user.id,
        });

        panel.close();
        route.loadData(true);
        toaster.success("New test order created!");
      } catch (err) {
        const msgErr = getResError(err);
        toaster.error(parseErrorMessage(msgErr));
      }
    },
  });

  const [records, setRecords] = useState<T_MedicalRecord[]>([]);
  const [testTypes, setTestTypes] = useState<T_CatalogueDetails[]>([]);

  useEffect(() => {
    medical_records.getMedicalRecords().then((r) => {
      setRecords(r);
    });

    test_orders.getTestCatalogues(false).then(setTestTypes);
  }, []);

  const getPatients = () => patients.getAllPatients();
  const currentPCode = form.register("patientCode").value;
  const currentMCode = form.register("medicalRecordCode").value;

  function toggle(v: string) {
    return () => {
      if (selectedType.includes(v)) {
        setSelectedType((c) => c.filter((q) => q !== v));
      } else {
        setSelectedType((c) => [...c, v]);
      }
    };
  }

  const pRecords = records.filter((b) => b.patientCode === currentPCode);
  const cRecords = pRecords.find((c) => c.medicalRecordCode === currentMCode);

  return (
    <div className="w-full h-full overflow-y-auto">
      <SlidePanelHeader
        title="Create Test Order"
        description="Create a new test order"
        icon="experiment"
      />

      <div className="p-8 **:[.input]:h-12 space-y-8">
        <AsyncSelect
          {...form.register("patientCode")}
          label="Patient"
          fetcher={getPatients}
          mapItem={(item) => ({
            name: item.fullName,
            value: item.patientCode,
            sub: item.patientCode,
          })}
        />

        {!currentPCode ||
          (pRecords.length ? (
            <>
              <Select
                label="Medical Records"
                options={pRecords.map((a) => ({
                  name: `[${a.medicalRecordCode}] ${a.diagnosis}`,
                  value: a.medicalRecordCode,
                  sub: a.createdAt,
                }))}
                {...form.register("medicalRecordCode")}
              />

              <MedicalRecordCard record={cRecords} />

              <div>
                <div className="mb-2">Test types ({selectedType.length} selected)</div>
                <div className="p-4 bg-base-200 gap-2 rounded-box grid grid-cols-2 *:h-32">
                  {testTypes.map((b) => {
                    return (
                      <div
                        className={
                          "rounded-field p-3 hover:brightness-70 transition-all flex coll spbtw " +
                          (selectedType.includes(b.abbreviation) ? "bg-primary/35!" : "")
                        }
                        onClick={toggle(b.abbreviation)}
                      >
                        <div className="font-bold">
                          <code>[{b.abbreviation}]</code> {b.fullName}
                        </div>
                        <div className="text-sm">{b.description}</div>
                      </div>
                    );
                  })}
                </div>
              </div>
              <Button
                className="submit-button"
                loading={form.loading}
                children="Create Order"
                onClick={form.submit}
                icon="send"
              />
            </>
          ) : (
            <div className="alert alert-error">
              <Icon name="error" />
              Cannot create test order for patient. Reason: No medical record found
            </div>
          ))}
      </div>

      <div className="h-32"></div>
    </div>
  );
}
