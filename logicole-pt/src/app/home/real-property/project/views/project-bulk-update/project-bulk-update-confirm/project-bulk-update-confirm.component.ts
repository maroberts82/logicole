import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {ProjectBulkUpdateService} from '../../../../services/project-bulk-update.service';
import {StateNavigationService} from '../../../../../../services/state-navigation.service';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {ProjectService} from '../../../../services/project.service';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {PermissionService} from '../../../../../../services/permission.service';
import {Transition} from '@uirouter/core';
import {UtilService} from '../../../../../../services/util.service';
import {takeUntil} from 'rxjs/operators';
import {ProjectBulkUpdate} from '../../../models/project-bulk-update.model';

@Component({
  selector: 'lc-project-bulk-update-confirm',
  templateUrl: './project-bulk-update-confirm.component.html'
})
export class ProjectBulkUpdateConfirmComponent implements OnInit, OnDestroy {

  @ViewChild('fieldsWrapper', {static: true})
  public fieldsWrapperComponent: LcDataWrapperComponent;
  public fieldsWrapperSettings: LcDataWrapperSettings = {
    id: 'fieldsWrapper',
    title: 'Selected Fields for Bulk Update',
    showRefresh: false,
    isInnerObject: true
  };

  @ViewChild('sectionsWrapper', {static: true})
  public projectsWrapperComponent: LcDataWrapperComponent;
  public projectsWrapperSettings: LcDataWrapperSettings = {
    id: 'sectionsWrapper',
    title: 'Selected Projects for Bulk Update',
    paginationSettings: {
      itemsPerPage: 200
    },
    showRefresh: false,
    isInnerObject: true
  };

  public projectsPagingSelections: Array<number> = [25, 50, 100, 200, 500];

  private transitionParams: any;
  public selectedProjectIds: string[] = [];
  public projectBulkUpdates: ProjectBulkUpdate[] = [];
  public cascadeActive: boolean = false;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(public projectBulkUpdateService: ProjectBulkUpdateService,
              public projectService: ProjectService,
              private permissionService: PermissionService,
              private transition: Transition,
              private utilService: UtilService,
              private navigationService: StateNavigationService) { }

  public ngOnInit() {
    if (!this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_PROJECT_BULK_UPDATE_CONFIRM)) {
      this.navigationService.navigateTo(RouteConstants.REAL_PROPERTY_PROJECT_MANAGEMENT);
    } else {
      this.transitionParams = this.transition.params();
      if (this.transitionParams && this.transitionParams.ids) {
        this.selectedProjectIds = this.utilService.deepCopy(this.transitionParams.ids);
        this.projectBulkUpdateService.getProjectBulkUpdates(this.selectedProjectIds)
          .pipe(takeUntil(this.destroy$))
          .subscribe(results => {
            results.forEach(projectBulkUpdate => {
              this.projectBulkUpdates.push(new ProjectBulkUpdate({
                ...projectBulkUpdate,
                isProjectActiveFormatted: this.utilService.getActiveFormatted(projectBulkUpdate.isProjectActive)
              }));
            });
          });
      }
      this.projectBulkUpdateService.setProjectBulkUpdateConfirmHeaderText();
    }
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public confirmBulkUpdates() {
    this.projectBulkUpdateService.confirmBulkUpdates(this.cascadeActive);
  }

  public goBack() {
    this.navigationService.back();
  }
}
