/**
 * System privilege codes enum
 */
export enum PrivilegeCode {
  /** Delete role from system */
  ROLE_DELETE = "role.delete",

  /** Modify user information */
  USER_UPDATE = "user.update",

  /** Delete user account */
  USER_DELETE = "user.delete",

  /** Lock or deactivate user account */
  USER_LOCK = "user.lock",

  /** Sync configuration flagsets */
  CONFIG_FLAGSET_SYNC = "configs.flagset.sync",

  /** View user information */
  USER_VIEW = "user.view",

  /** View test order details */
  TESTORDER_VIEW = "testorder.view",

  /** Review and approve test order */
  TESTORDER_REVIEW = "testorder.review",

  /** AI-assisted review for test orders */
  TESTORDER_AI_REVIEW = "testorder.ai_review",

  /** View comments */
  COMMENT_VIEW = "comment.view",

  /** Edit existing comment */
  COMMENT_UPDATE = "comment.update",

  /** Apply flagging configurations */
  CONFIG_FLAGGING_APPLY = "configs.flagging.apply",

  /** View system event logs */
  EVENTLOG_VIEW = "eventlog.view",

  /** Create new test order */
  TESTORDER_CREATE = "testorder.create",

  /** Edit existing test order */
  TESTORDER_UPDATE = "testorder.update",

  /** Deactivate instrument */
  INSTRUMENT_DEACTIVATE = "instrument.deactivate",

  /** Execute instrument operations */
  INSTRUMENT_EXECUTE = "instrument.execute",

  /** View all role and role details */
  ROLE_VIEW = "view.role",

  /** Create new role */
  ROLE_CREATE = "role.create",

  /** Update existing role */
  ROLE_UPDATE = "role.update",

  /** Create new user account */
  USER_CREATE = "user.create",

  /** Delete test order */
  TESTORDER_DELETE = "testorder.delete",

  /** Add new comment */
  COMMENT_CREATE = "comment.create",

  /** Delete comment */
  COMMENT_DELETE = "comment.delete",

  /** Only have right to view patient test orders and patient test order results. */
  READ_ONLY = "read only",

  /** user can view all privileges */
  PRIVILEGE_VIEW = "view list privileges",

  /** Create new reagent */
  CREATE_REAGENT = "create.reagent",

  /** View list reagent */
  VIEW_REAGENT = "view.reagent",

  /** update reagent */
  UPDATE_REAGENT = "update.reagent",

  /** delete  reagent */
  DELETE_REAGENT = "delete.reagent",

  /** Allows soft-deleting instruments. */
  DELETE_INSTRUMENT = "delete.instrument",

  /** Allows updating instrument details and changing its operational mode. */
  UPDATE_INSTRUMENT = "update.instrument",

  /** Allows creating new laboratory instruments. */
  CREATE_INSTRUMENT = "create.instrument",

  /** Allows viewing instrument details and list (Read/Search). */
  VIEW_INSTRUMENT = "view.instrument",

  /** Allows creating new system configuration records. */
  CREATE_CONFIG = "create.config",

  /** Allows soft-deleting system configuration records. */
  DELETE_CONFIG = "delete.config",

  /** Allows viewing configuration details, lists, and search results (Read/Search). */
  VIEW_CONFIG = "view.config",

  /** Allows updating existing system configuration records. */
  UPDATE_CONFIG = "update.config",

  /** Allows logging new reagent supply receipts/history records. */
  CREATE_REAGENT_SUPPLY = "create.reagent.supply",

  /** Allows viewing and searching reagent supply history records. */
  VIEW_REAGENT_SUPPLY = "view.reagent.supply",

  /** Create new blood analysis */
  CREATE_BLOOD_ANALYSIS = "blood-analysis",

  /** Update test order information */
  UPDATE_TEST_ORDER = "test_order.update",

  /** Update medical record information */
  UPDATE_MEDICAL_RECORD = "medical_record.update",

  /** Update patient information */
  UPDATE_PATIENT = "patient.update",

  /** Delete test order */
  DELETE_TEST_ORDER = "test_order.delete",

  /** Create a new medical record */
  CREATE_MEDICAL_RECORD = "medical_record.create",

  /** View patient details */
  VIEW_PATIENT = "patient.view",

  /** View medical record details */
  VIEW_MEDICAL_RECORD = "medical_record.view",

  /** Create a new patient */
  CREATE_PATIENT = "patient.create",

  /** Delete patient record */
  DELETE_PATIENT = "patient.delete",

  /** Create a new test order */
  CREATE_TEST_ORDER = "test_order.create",

  /** View test order details */
  VIEW_TEST_ORDER = "test_order.view",

  /** Delete medical record */
  DELETE_MEDICAL_RECORD = "medical_record.delete",

  /** [Misc] Disable route options */
  DISABLED = "view.disabled",
}

export function checkPrivileges(input: string[], target: PrivilegeCode[]) {
  const mapped = input.map((p) => PrivilegeCode[p as keyof typeof PrivilegeCode]);

  if (mapped.length < target.length) {
    return false;
  }

  for (const p of target) {
    const included = mapped.includes(p);
    if (!included) return false;
  }

  return true;
}
