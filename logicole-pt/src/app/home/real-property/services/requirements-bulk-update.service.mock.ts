import {Injectable} from '@angular/core';
import {BulkUpdateResults} from '../models/bulk-update-results';
import {RequirementSummary} from '../requirements/models/requirement-summary.model';

@Injectable()
export class RequirementsBulkUpdateServiceMock {

  public selectedRequirementSummaries: RequirementSummary[] = [];
  public requirementsBulkUpdateResults: BulkUpdateResults = new BulkUpdateResults();

  constructor() {
  }

  public setRecordStatus(state: string) {
  }

  private initializeSelected() {
  }

  private goToRequirementBulkUpdateConfirm() {
  }

  public goToRequirementBulkUpdateResults() {
  }

  public setRequirementBulkUpdateConfirmHeaderText() {
  }

  public confirmBulkUpdates(cascade: boolean) {
  }

  private clearBulkUpdates() {
  }

  private buildRequirementsIds() {

  }

}
