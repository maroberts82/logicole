import {Injectable} from '@angular/core';
import {LoggerService} from 'app/services/logger/logger.service';
import {RouteConstants} from '@lc-constants/*';
import {UtilService} from '../../../services/util.service';
import {StateNavigationService} from '../../../services/state-navigation.service';
import {ProjectSummary} from '../project/models/project-summary.model';
import {ProjectService} from './project.service';
import {ProjectApiService} from './project-api.service';
import {BulkUpdateResults} from '../models/bulk-update-results';
import {Observable} from 'rxjs';
import {ProjectBulkUpdate} from '../project/models/project-bulk-update.model';

@Injectable({
  providedIn: 'root'
})
export class ProjectBulkUpdateService {
  public RECORD_STATUS: string = 'Record Status';

  public recordStatusLabel: string = 'Record Status';

  public isRecordStatusActiveSelected: boolean = false;
  public isRecordStatusInactiveSelected: boolean = false;

  public selectedProjectSummaries: ProjectSummary[] = [];

  public projectBulkUpdateConfirmHeaderText: string = '';
  public projectBulkUpdateResults: BulkUpdateResults = new BulkUpdateResults();

  constructor(private logger: LoggerService,
              public utilService: UtilService,
              private navigationService: StateNavigationService,
              private projectService: ProjectService,
              private projectApiService: ProjectApiService) {
  }

  private initializeSelected() {
    this.isRecordStatusActiveSelected = false;
    this.isRecordStatusInactiveSelected = false;
  }

  private goToProjectBulkUpdateConfirm(selectedProjectIds: string[]) {
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.REAL_PROPERTY_PROJECT_BULK_UPDATE_CONFIRM, {
      ids: selectedProjectIds
    });
  }

  public getProjectBulkUpdates(ids: string[]): Observable<ProjectBulkUpdate[]> {
    return this.projectApiService.getProjectBulkUpdatesByIds(ids);
  }

  public goToProjectBulkUpdateResults() {
    this.navigationService.navigateTo(RouteConstants.REAL_PROPERTY_PROJECT_BULK_UPDATE_RESULTS);
  }

  public setProjectBulkUpdateConfirmHeaderText() {
    this.projectBulkUpdateConfirmHeaderText = 'Bulk Update - Confirm';
  }

  public confirmBulkUpdates(cascade: boolean) {
    const projectIds: string[] = [];
    this.selectedProjectSummaries.forEach(projectSummary => {
      projectIds.push(projectSummary.id);
    });

    let isActive: boolean;
    if (this.isRecordStatusActiveSelected) {
      isActive = true;
    } else if (this.isRecordStatusInactiveSelected) {
      isActive = false;
    }

    if (this.isRecordStatusActiveSelected || this.isRecordStatusInactiveSelected) {
      this.projectApiService.bulkSetProjectsActive(projectIds, isActive, cascade).subscribe(result => {
        this.projectBulkUpdateResults = new BulkUpdateResults(result);
        this.clearBulkUpdates();
        this.projectService.refreshProjectManagementDataRequired$.next(true);
        this.goToProjectBulkUpdateResults();
      });
    }
  }

  private clearBulkUpdates() {
    this.initializeSelected();
  }

  private buildProjectIds() {
    this.selectedProjectSummaries = [];
    this.projectService.selectedProjectSummaries.forEach(projectSummary => {
      this.selectedProjectSummaries.push(projectSummary);
    });
  }

  public setRecordStatus(state: string, selectedProjectIds: string[]) {
    this.buildProjectIds();
    this.clearBulkUpdates();
    if (state === 'ACTIVE') {
      this.isRecordStatusActiveSelected = true;
    } else {
      this.isRecordStatusInactiveSelected = true;
    }
    this.goToProjectBulkUpdateConfirm(selectedProjectIds);
  }
}
