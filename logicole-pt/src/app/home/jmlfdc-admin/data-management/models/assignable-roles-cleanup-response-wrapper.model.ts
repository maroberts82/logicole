import {AssignableRolesCleanupResponse} from './assignable-roles-cleanup-response.model';

export class AssignableRolesCleanupResponseWrapper{
  public cleanupResponses: AssignableRolesCleanupResponse[] = [];

  constructor(obj?: AssignableRolesCleanupResponseWrapper) {
    this.cleanupResponses = obj && obj.cleanupResponses || null;
  }
}
