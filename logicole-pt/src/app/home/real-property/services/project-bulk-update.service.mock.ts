import {Injectable} from '@angular/core';
import {ProjectSummary} from '../project/models/project-summary.model';
import {BulkUpdateResults} from '../models/bulk-update-results';

@Injectable()
export class ProjectBulkUpdateServiceMock {

  public selectedProjectSummaries: ProjectSummary[] = [];
  public projectBulkUpdateResults: BulkUpdateResults = new BulkUpdateResults();

  constructor() {
  }

  public setRecordStatus(state: string) {
  }

  private initializeSelected() {
  }

  private goToProjectBulkUpdateConfirm() {
  }

  public goToProjectBulkUpdateResults() {
  }

  public setProjectBulkUpdateConfirmHeaderText() {
  }

  public confirmBulkUpdates() {
  }

  private clearBulkUpdates() {
  }

  private buildProjectIds() {

  }
}
