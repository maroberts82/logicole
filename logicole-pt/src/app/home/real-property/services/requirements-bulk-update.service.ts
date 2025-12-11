import { Injectable } from '@angular/core';
import {BulkUpdateResults} from '../models/bulk-update-results';
import {LoggerService} from '@lc-logger-service';
import {UtilService} from '../../../services/util.service';
import {StateNavigationService} from '../../../services/state-navigation.service';
import {RouteConstants} from '@lc-constants/*';
import {RequirementsService} from './requirements.service';
import {RequirementsApiService} from './requirements-api.service';
import {RequirementSummary} from '../requirements/models/requirement-summary.model';

@Injectable({
  providedIn: 'root'
})
export class RequirementsBulkUpdateService {
  public RECORD_STATUS: string = 'Record Status';

  public recordStatusLabel: string = 'Record Status';

  public isRecordStatusActiveSelected: boolean = false;
  public isRecordStatusInactiveSelected: boolean = false;

  public selectedRequirementSummaries: RequirementSummary[] = [];
  public selectedRequirementIds: string[] = [];

  public requirementsBulkUpdateConfirmHeaderText: string = '';
  public requirementsBulkUpdateResults: BulkUpdateResults = new BulkUpdateResults();

  constructor(private logger: LoggerService,
              public utilService: UtilService,
              private navigationService: StateNavigationService,
              private requirementsService: RequirementsService,
              private requirementsApiService: RequirementsApiService) {
  }

  private initializeSelected() {
    this.isRecordStatusActiveSelected = false;
    this.isRecordStatusInactiveSelected = false;
  }

  private goToRequirementBulkUpdateConfirm() {
    this.navigationService.navigateTo(RouteConstants.REAL_PROPERTY_REQUIREMENT_BULK_UPDATE_CONFIRM);
  }

  public goToRequirementBulkUpdateResults() {
    this.navigationService.navigateTo(RouteConstants.REAL_PROPERTY_REQUIREMENT_BULK_UPDATE_RESULTS);
  }

  public setRequirementBulkUpdateConfirmHeaderText() {
    this.requirementsBulkUpdateConfirmHeaderText = 'Bulk Update - Confirm';
  }

  public confirmBulkUpdates(cascade: boolean) {
    const requirementsIds: string[] = [];
    this.selectedRequirementSummaries.forEach(requirementSummary => {
      requirementsIds.push(requirementSummary.id);
    });

    let isActive: boolean;
    if (this.isRecordStatusActiveSelected) {
      isActive = true;
    } else if (this.isRecordStatusInactiveSelected) {
      isActive = false;
    }

    if (this.isRecordStatusActiveSelected || this.isRecordStatusInactiveSelected) {
      this.requirementsApiService.bulkSetRequirementsActive(requirementsIds, isActive, cascade).subscribe(result => {
        this.requirementsBulkUpdateResults = new BulkUpdateResults(result);
        this.clearBulkUpdates();
        this.requirementsService.refreshRequirementManagement$.next(true);
        this.goToRequirementBulkUpdateResults();
      });
    }
  }

  private clearBulkUpdates() {
    this.initializeSelected();
  }

  private buildRequirementsIds() {
    this.selectedRequirementSummaries = [];
    this.selectedRequirementIds = [];
    this.requirementsService.requirementSelections.forEach(requirementSummary => {
      this.selectedRequirementSummaries.push(requirementSummary);
      this.selectedRequirementIds.push(requirementSummary.id);
    });
  }

  public setRecordStatus(state: string) {
    this.buildRequirementsIds();
    this.clearBulkUpdates();
    if (state === 'ACTIVE') {
      this.isRecordStatusActiveSelected = true;
    } else {
      this.isRecordStatusInactiveSelected = true;
    }
    this.goToRequirementBulkUpdateConfirm();
  }
}
