import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {ButtonTypeEnum, LcDataWrapperComponent, LcDataWrapperSettings, LcMessageBox2Component} from '@lc-common-components';
import {FacilityBulkUpdateService} from '../../../../services/facility-bulk-update.service';
import {StateNavigationService} from '../../../../../../services/state-navigation.service';
import {FacilityService} from '../../../../services/facility.service';
import {BulkUpdateResults} from '../../../../models/bulk-update-results';
import {Subject} from 'rxjs';
import {finalize, takeUntil} from 'rxjs/operators';
import {FacilityChildrenStatus} from '../../../../models/facility-children-status.model';
import {MessageBoxConfiguration} from '@lc-app-models';
import {FacilitySummary} from '../../../../models/facility-summary.model';
import {PermissionService} from '../../../../../../services/permission.service';
import {ElementConstants, RouteConstants} from '@lc-constants/*';

@Component({
  selector: 'lc-facility-bulk-update-confirm',
  templateUrl: './facility-bulk-update-confirm.component.html',
  styles: []
})
export class FacilityBulkUpdateConfirmComponent implements OnInit, OnDestroy {
  @ViewChild('fieldsWrapper', {static: true})
  public fieldsWrapperComponent: LcDataWrapperComponent;
  public fieldsWrapperSettings: LcDataWrapperSettings = {
    id: 'fieldsWrapper',
    title: 'Selected Fields for Bulk Update',
    showRefresh: false,
    isInnerObject: true
  };

  @ViewChild('facilitiesWrapper', {static: true})
  public facilitiesWrapperComponent: LcDataWrapperComponent;
  public facilitiesWrapperSettings: LcDataWrapperSettings = {
    id: 'facilitiesWrapper',
    title: 'Selected Facilities for Bulk Update',
    paginationSettings: {
      itemsPerPage: 200
    },
    showRefresh: false,
    isInnerObject: true
  };

  @ViewChild('confirmChangeYesNoBox', {static: true}) public confirmChangeYesNoBox: LcMessageBox2Component;
  @ViewChild('confirmInactiveChangeBox', {static: true}) public confirmInactiveChangeBox: LcMessageBox2Component;
  @ViewChild('confirmActiveChangeBox', {static: true}) public confirmActiveChangeBox: LcMessageBox2Component;

  public facilityPagingSelections: Array<number> = [25, 50, 100, 200, 500];

  public selectedFacilitySummary: FacilitySummary;
  public facilityChildrenStatuses: FacilityChildrenStatus[] = [];
  public totalChildrenByStatus: number = 0;
  public loadingChildCounts: boolean = false;

  public confirmYesNoBoxConfig: MessageBoxConfiguration = {
    showButtons: 'showYesNoButtons',
    modalSize: 'medium',
    allowBackdropClickToClose: false
  };

  public confirmInactiveBoxConfig: MessageBoxConfiguration = {
    showButtons: 'showCloseButton',
    modalSize: 'large',
    allowBackdropClickToClose: false
  };

  public confirmActiveBoxConfig: MessageBoxConfiguration = {
    showButtons: 'showYesNoCascadeButtons',
    modalSize: 'large',
    allowBackdropClickToClose: false
  };

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(public facilityBulkUpdateService: FacilityBulkUpdateService,
              public facilityService: FacilityService,
              private logger: LoggerService,
              private stateNavigationService: StateNavigationService,
              private permissionService: PermissionService,
              private navigationService: StateNavigationService) {
  }

  public ngOnInit() {
    if (!this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_FACILITY_BULK_UPDATE_CONFIRM)) {
      this.navigationService.navigateTo(RouteConstants.REAL_PROPERTY_FACILITY_MANAGEMENT);
    } else {
      if (this.facilityService.selectedFacilitySummaries && this.facilityService.selectedFacilitySummaries.length === 1){
        this.selectedFacilitySummary = this.facilityService.selectedFacilitySummaries[0];
      }
    }
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public goBack(): void {
    this.stateNavigationService.back();
  }

  public onConfirmBulkUpdates(cascade: boolean): void {
    const facilityIds: string[] = [];
    for (let i = 0; i < this.facilityService.selectedFacilitySummaries.length; i++) {
      facilityIds.push(this.facilityService.selectedFacilitySummaries[i].id);
    }

    if (this.facilityBulkUpdateService.isRecordStatusActiveSelected) {
      this.facilityBulkUpdateService.bulkUpdateFacilitiesActive(facilityIds, cascade)
        .pipe(takeUntil(this.destroy$))
        .subscribe(result => {
          this.facilityBulkUpdateService.facilityBulkUpdateResults = new BulkUpdateResults(result);
          this.facilityBulkUpdateService.clearBulkUpdates();
          this.facilityService.refreshFacilityManagementDataRequired$.next(true);
          this.facilityBulkUpdateService.goToFacilityBulkUpdateResults();
        });
    } else {
      this.facilityBulkUpdateService.bulkUpdateFacilitiesInactive(facilityIds)
        .pipe(takeUntil(this.destroy$))
        .subscribe(result => {
          this.facilityBulkUpdateService.facilityBulkUpdateResults = new BulkUpdateResults(result);
          this.facilityBulkUpdateService.clearBulkUpdates();
          this.facilityService.refreshFacilityManagementDataRequired$.next(true);
          this.facilityBulkUpdateService.goToFacilityBulkUpdateResults();
        });
    }
  }

  public onConfirmButtonClicked(): void {
    this.facilityChildrenStatuses = [];
    this.totalChildrenByStatus = 0;
    this.loadingChildCounts = true;

    this.facilityService.getFacilityChildrenStatusCounts(this.selectedFacilitySummary.id, !this.facilityBulkUpdateService.isRecordStatusActiveSelected)
      .pipe(
        takeUntil(this.destroy$),
        finalize(() => this.loadingChildCounts = false)
      )
      .subscribe(result => {
        result.forEach(childrenStatus => {
          const currentChildrenStatus: FacilityChildrenStatus = new FacilityChildrenStatus(childrenStatus);
          this.facilityChildrenStatuses.push(currentChildrenStatus);
          this.totalChildrenByStatus = this.totalChildrenByStatus + currentChildrenStatus.count;
        });
        if (this.totalChildrenByStatus === 0) {
          this.confirmChangeYesNoBox.showDialog();
        } else if (this.totalChildrenByStatus > 0 && !this.facilityBulkUpdateService.isRecordStatusActiveSelected) {
          this.confirmInactiveChangeBox.showDialog();
        } else if (this.totalChildrenByStatus > 0 && this.facilityBulkUpdateService.isRecordStatusActiveSelected) {
          this.confirmActiveChangeBox.showDialog();
        }
      });
  }

  public onConfirmDialogButtonClicked(action: ButtonTypeEnum, messageBox: LcMessageBox2Component): void {
    switch (action) {
      case ButtonTypeEnum.Yes:
      case ButtonTypeEnum.YesCascade:
        this.onConfirmBulkUpdates((action === ButtonTypeEnum.YesCascade));
        break;
      case ButtonTypeEnum.No:
      case ButtonTypeEnum.Close:
        messageBox.hideDialog();
        break;
    }
  }
}
