import React from "react";
import { Icon } from "@components/icons/google";

import type { T_MedicalRecord } from "@services/data/patients/type";
import UserDisplay from "./user-info";

interface MedicalRecordCardProps {
  record?: T_MedicalRecord;
}

export default function MedicalRecordCard({ record }: MedicalRecordCardProps) {
  if (!record) return "";

  const formatDate = (dateString: string) => {
    return new Date(dateString).toLocaleDateString("en-US", {
      year: "numeric",
      month: "short",
      day: "numeric",
    });
  };

  const formatDateTime = (dateString: string) => {
    return new Date(dateString).toLocaleString("en-US", {
      year: "numeric",
      month: "short",
      day: "numeric",
      hour: "2-digit",
      minute: "2-digit",
    });
  };

  return (
    <div className="card bg-base-100 shadow-xl hover:shadow-2xl transition-shadow duration-200 border border-base-300">
      <div className="card-body bg-base-300 rounded-t-2xl p-4">
        <div className="flex items-start justify-between">
          <div>
            <h3 className="card-title text-lg mb-1">{record.fullName}</h3>
            <div className="text-sm opacity-80">Record: {record.medicalRecordCode}</div>
          </div>
          <div className="badge badge-lg gap-2">
            <Icon name="description" />
            <span>
              {record.testResultIds.length} Test
              {record.testResultIds.length !== 1 ? "s" : ""}
            </span>
          </div>
        </div>
      </div>

      <div className="card-body">
        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
          <div className="flex items-center gap-3">
            <div className="avatar placeholder">
              <div className="bg-base-200 text-base-content rounded-lg p-4">
                <Icon name="person" />
              </div>
            </div>
            <div>
              <div className="text-xs text-base-content opacity-60">Patient Code</div>
              <div className="text-sm font-semibold">{record.patientCode}</div>
            </div>
          </div>

          <div className="flex items-center gap-3">
            <div className="avatar placeholder">
              <div className="bg-base-200 text-base-content rounded-lg p-4">
                <Icon name="event" />
              </div>
            </div>
            <div>
              <div className="text-xs text-base-content opacity-60">Visit Date</div>
              <div className="text-sm font-semibold">{formatDate(record.visitDate)}</div>
            </div>
          </div>
        </div>

        <div className="divider my-2"></div>

        <div className="*:my-4">
          <div className="flex items-center gap-2 mb-2">
            <Icon name="medical_services" />
            <h4 className="font-semibold">Diagnosis</h4>
          </div>
          <div className="alert shadow-lg">
            <Icon name="diagnosis" />
            <span className="text-sm">{record.diagnosis || "No diagnosis recorded"}</span>
          </div>
        </div>

        {record.clinicalNotes && (
          <div className="*:my-4">
            <div className="flex items-center gap-2 mb-2">
              <Icon name="note_alt" />
              <h4 className="font-semibold">Clinical Notes</h4>
            </div>
            <div className="alert shadow-lg">
              <Icon name="info" />
              <span className="text-sm line-clamp-3">{record.clinicalNotes}</span>
            </div>
          </div>
        )}

        <div className="divider my-2"></div>
        <div className="flex items-center justify-between text-xs opacity-60">
          <div className="flex items-center gap-2">
            <Icon name="schedule" />
            <span>Updated: {formatDateTime(record.updatedAt)}</span>
          </div>
          <UserDisplay id={record.updatedBy} label="Created by: " />
        </div>
      </div>
    </div>
  );
}
