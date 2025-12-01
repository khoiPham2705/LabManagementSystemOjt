import React from "react";

import { Icon } from "@components/icons/google";
import type { T_PatientDetails } from "@services/data/patients/type";
import { format } from "@utils/date";

const formatDate = (dateString: string) => {
  return format(dateString);
};

const calculateAge = (dateOfBirth: string) => {
  const today = new Date();
  const birthDate = new Date(dateOfBirth);
  let age = today.getFullYear() - birthDate.getFullYear();
  const monthDiff = today.getMonth() - birthDate.getMonth();

  if (monthDiff < 0 || (monthDiff === 0 && today.getDate() < birthDate.getDate())) {
    age--;
  }

  return age;
};

interface PatientCardProps {
  patient: T_PatientDetails;
  onClick?: (patientId: string) => void;
  onEdit?: (patientId: string) => void;
  onViewHistory?: (patientId: string) => void;
}

export default function PatientCard({ patient, onClick, onEdit, onViewHistory }: PatientCardProps) {
  const getGenderIcon = (gender: string) => {
    const genderLower = gender.toLowerCase();
    if (genderLower === "male" || genderLower === "m") return "male";
    if (genderLower === "female" || genderLower === "f") return "female";
    return "person";
  };

  const handleEdit = (e: React.MouseEvent) => {
    e.stopPropagation();
    onEdit?.(patient.patientId);
  };

  const handleViewHistory = (e: React.MouseEvent) => {
    e.stopPropagation();
    onViewHistory?.(patient.patientId);
  };

  const age = calculateAge(patient.dateOfBirth);

  return (
    <div
      className="card bg-base-100 border border-base-300 hover:shadow-md transition-all duration-200 cursor-pointer"
      onClick={() => onClick?.(patient.patientId)}
    >
      <div className="card-body p-4">
        <div className="flex items-start justify-between gap-2 mb-2">
          <div className="flex-1 min-w-0">
            <div className="flex items-center gap-2 mb-1">
              <h3 className="font-semibold text-base truncate">{patient.fullName}</h3>
              <div className="badge badge-sm badge-ghost gap-1">
                <Icon name={getGenderIcon(patient.gender)} />
                {age}y
              </div>
            </div>
            <p className="text-xs opacity-60">ID: {patient.patientCode}</p>
          </div>
        </div>

        <div className="space-y-1">
          {patient.phone && (
            <div className="flex items-center gap-2 text-sm opacity-70">
              <Icon name="phone" />
              <span className="truncate">{patient.phone}</span>
            </div>
          )}
          {patient.email && (
            <div className="flex items-center gap-2 text-sm opacity-70">
              <Icon name="email" />
              <span className="truncate">{patient.email}</span>
            </div>
          )}
          {patient.address && (
            <div className="flex items-start gap-2 text-sm opacity-70">
              <Icon name="location_on" />
              <span className="line-clamp-1">{patient.address}</span>
            </div>
          )}
        </div>

        {patient.lastTestDate && (
          <div className="mt-2 p-2 bg-base-200 rounded-lg">
            <div className="flex items-center gap-2 text-xs">
              <Icon name="event_note" />
              <span className="font-semibold">Last test:</span>
              <span className="opacity-70">{formatDate(patient.lastTestDate)}</span>
            </div>
          </div>
        )}

        {(onEdit || onViewHistory) && (
          <div className="flex items-center justify-end gap-2 mt-2 pt-2 border-t border-base-300">
            {onViewHistory && (
              <button onClick={handleViewHistory} className="btn btn-xs btn-ghost gap-1">
                <Icon name="history" />
                History
              </button>
            )}
            {onEdit && (
              <button onClick={handleEdit} className="btn btn-xs btn-ghost gap-1">
                <Icon name="edit" />
                Edit
              </button>
            )}
          </div>
        )}
      </div>
    </div>
  );
}
