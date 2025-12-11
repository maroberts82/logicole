export enum UserRequestStatus {
  PRESUBMITTAL = 'Pre-submittal',
  SENT_TO_SUPERVISOR_FOR_REWORK = 'Sent to Supervisor for Rework',
  WITHDRAWN_FROM_ACCESS_MANAGER = 'Withdrawn from Access Manager',
  SENT_TO_ACCESS_MANAGER_FOR_REVIEW = 'Sent to Access Manager for Review',
  WITHDRAWN_FROM_CANDIDATE = 'Withdrawn from Candidate',
  SENT_TO_CANDIDATE_FOR_COMPLETION = 'Sent to Candidate for Completion',
  REQUIREMENT_VERIFICATION = 'Requirement Verification',
  ACCESS_MANAGERS_APPROVED = 'Approved by Access Manager',
  ACCESS_MANAGERS_REJECTED = 'Rejected by Access Manager',
  ACTIVATED = 'Activated',
  CANCELLED = 'Cancelled',
  USER_DECLINED = 'User Declined'
}
