import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {StateNavigationService} from '../../../../../../services/state-navigation.service';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {PermissionService} from '../../../../../../services/permission.service';
import {RequirementsBulkUpdateService} from '../../../../services/requirements-bulk-update.service';
import {RequirementsService} from '../../../../services/requirements.service';

@Component({
  selector: 'lc-requirement-bulk-update-confirm',
  templateUrl: './requirement-bulk-update-confirm.component.html'
})
export class RequirementBulkUpdateConfirmComponent implements OnInit, OnDestroy {

  @ViewChild('fieldsWrapper', {static: true})
  public fieldsWrapperComponent: LcDataWrapperComponent;
  public fieldsWrapperSettings: LcDataWrapperSettings = {
    id: 'fieldsWrapper',
    title: 'Selected Fields for Bulk Update',
    showRefresh: false,
    isInnerObject: true
  };

  @ViewChild('sectionsWrapper', {static: true})
  public requirementsWrapperComponent: LcDataWrapperComponent;
  public requirementsWrapperSettings: LcDataWrapperSettings = {
    id: 'sectionsWrapper',
    title: 'Selected Requirements for Bulk Update',
    paginationSettings: {
      itemsPerPage: 200
    },
    showRefresh: false,
    isInnerObject: true
  };

  public requirementsPagingSelections: Array<number> = [25, 50, 100, 200, 500];
  public cascadeActive: boolean = false;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(public requirementsBulkUpdateService: RequirementsBulkUpdateService,
              public requirementsService: RequirementsService,
              private permissionService: PermissionService,
              private navigationService: StateNavigationService) { }

  public ngOnInit() {
    if (!this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_REQUIREMENT_BULK_UPDATE_CONFIRM)) {
      this.navigationService.navigateTo(RouteConstants.REAL_PROPERTY_REQUIREMENTS_MANAGEMENT);
    } else {
      this.requirementsBulkUpdateService.setRequirementBulkUpdateConfirmHeaderText();
    }
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public confirmBulkUpdates() {
    this.requirementsBulkUpdateService.confirmBulkUpdates(true);
  }

  public goBack() {
    this.navigationService.back();
  }
}
