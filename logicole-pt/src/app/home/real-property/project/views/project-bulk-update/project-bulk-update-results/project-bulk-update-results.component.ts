import {Component, OnDestroy, OnInit} from '@angular/core';
import {StateNavigationService} from '../../../../../../services/state-navigation.service';
import {ProjectService} from '../../../../services/project.service';
import {ProjectBulkUpdateService} from '../../../../services/project-bulk-update.service';
import {ProjectSummary} from '../../../models/project-summary.model';
import {UtilService} from '../../../../../../services/util.service';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {Subject} from 'rxjs';
import {PermissionService} from '../../../../../../services/permission.service';

@Component({
  selector: 'lc-project-bulk-update-results',
  templateUrl: './project-bulk-update-results.component.html'
})
export class ProjectBulkUpdateResultsComponent implements OnInit, OnDestroy {

  public failedProjectSummaries: {
    projectSummary: ProjectSummary,
    errorMsg: string
  }[] = [];

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(
    public projectService: ProjectService,
    private navigationService: StateNavigationService,
    public projectBulkUpdateService: ProjectBulkUpdateService,
    private permissionService: PermissionService,
    private utilService: UtilService) { }

  public ngOnInit() {
    if (!this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_PROJECT_BULK_UPDATE_RESULTS)) {
      this.goToProjectManagement();
    } else {
      this.populateProjectSummaries();
    }
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private populateProjectSummaries() {
    this.projectBulkUpdateService.projectBulkUpdateResults.failedItems.forEach(failedItem => {
      const projectSummary: ProjectSummary = this.projectService.selectedProjectSummaries.find(projectSummary => projectSummary.id === failedItem.id);
      if (!this.utilService.isNullOrEmpty(projectSummary)) {
        this.failedProjectSummaries.push({
          projectSummary: projectSummary,
          errorMsg: failedItem.errorMsg
        });
      }
    });
  }

  public goToProjectManagement() {
    this.navigationService.navigateTo(RouteConstants.REAL_PROPERTY_PROJECT_MANAGEMENT);
  }
}
