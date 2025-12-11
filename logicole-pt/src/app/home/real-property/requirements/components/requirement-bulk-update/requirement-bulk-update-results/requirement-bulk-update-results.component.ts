import {Component, OnDestroy, OnInit} from '@angular/core';
import {StateNavigationService} from '../../../../../../services/state-navigation.service';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {Subject} from 'rxjs';
import {PermissionService} from '../../../../../../services/permission.service';
import {RequirementsService} from '../../../../services/requirements.service';
import {RequirementSummary} from '../../../models/requirement-summary.model';
import {RequirementsBulkUpdateService} from '../../../../services/requirements-bulk-update.service';

@Component({
  selector: 'lc-requirement-bulk-update-results',
  templateUrl: './requirement-bulk-update-results.component.html'
})
export class RequirementBulkUpdateResultsComponent implements OnInit, OnDestroy {

  public failedRequirementSummaries: {
    requirementSummary: RequirementSummary,
    errorMsg: string
  }[] = [];

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(
    public requirementsService: RequirementsService,
    private navigationService: StateNavigationService,
    public requirementsBulkUpdateService: RequirementsBulkUpdateService,
    private permissionService: PermissionService) { }

  public ngOnInit() {
    if (!this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_REQUIREMENT_BULK_UPDATE_RESULTS)) {
      this.goToRequirementManagement();
    } else {
      this.populateRequirementSummaries();
    }
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private populateRequirementSummaries() {
    const selectedRequirementSummaries = this.requirementsBulkUpdateService.selectedRequirementSummaries;
    this.failedRequirementSummaries = this.requirementsBulkUpdateService.requirementsBulkUpdateResults.failedItems
      .reduce(function (result, failedItem) {
        const selectedRequirementSummary = selectedRequirementSummaries.find(requirement => requirement.id === failedItem.id);
        if (selectedRequirementSummary) {
          result.push({
            requirementSummary: selectedRequirementSummary,
            errorMsg: failedItem.errorMsg
          });
        }
        return result;
      }, []);
  }

  public goToRequirementManagement() {
    this.navigationService.navigateTo(RouteConstants.REAL_PROPERTY_REQUIREMENTS_MANAGEMENT);
  }
}
