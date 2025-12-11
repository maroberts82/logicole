import {Component, OnDestroy, ViewChild} from '@angular/core';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {MaintenanceScheduleBulkUpdateService} from '../../services/maintenance-schedule-bulk-update.service';
import {RouteConstants} from '../../../../../constants';
import {Subject} from 'rxjs';
import {finalize, takeUntil} from 'rxjs/operators';

@Component({
  selector: 'lc-maintenance-schedule-bulk-update-confirmation',
  templateUrl: './maintenance-schedules-bulk-update-confirm.component.html'
})
export class MaintenanceSchedulesBulkUpdateConfirmComponent implements OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  @ViewChild('proceduresDataWrapper', {static: true})
  public schedulesDataWrapper: LcDataWrapperComponent;
  public schedulesDataWrapperSettings: LcDataWrapperSettings = {
    id: 'schedulesDataWrapper',
    title: 'Maintenance Schedules to Update',
    dataFields: [
      {label: 'Schedule Identifier', name: 'scheduleIdentifier', sortable: false, filterable: false, exportable: false},
      {
        label: 'Procedure',
        name: 'maintenanceProcedureRef.procedureIdentifier',
        sortable: false,
        filterable: false,
        exportable: false
      },
      {label: 'Equipment', name: 'assetRefsDisplay', sortable: false, filterable: false, exportable: false},
      {
        label: 'Quality Assurance',
        name: 'isQualityAssuranceDisplay',
        sortable: false,
        filterable: false,
        exportable: false
      },
      {label: 'Quality Control', name: 'isQualityControlDisplay', sortable: false, filterable: false, exportable: false},
      {
        label: 'Business Name',
        name: 'scheduleBusinessContact.businessContactRef.name',
        sortable: false,
        filterable: false,
        exportable: false
      },
      {label: 'Start', name: 'startDate', sortable: false, filterable: false, exportable: false},
      {label: 'End', name: 'endDate', sortable: false, filterable: false, exportable: false},
      {label: 'Recurrence', name: 'recurrence.recurrenceType', sortable: false, filterable: false, exportable: false}
    ],
    paginationSettings: {
      itemsPerPage: 20
    },
    isInnerObject: true
  };

  constructor(public maintenanceScheduleBulkUpdateService: MaintenanceScheduleBulkUpdateService,
              private navigationService: StateNavigationService) {
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public onBack(): void {
    this.navigationService.back();
  }

  public onConfirmBulkUpdates(): void {
    this.maintenanceScheduleBulkUpdateService.saveBulkUpdates()
      .pipe(
        takeUntil(this.destroy$),
        finalize(() => {
          this.navigationService.navigateToState(RouteConstants.ASSET_MAINTENANCE_SCHEDULES_BULK_UPDATE_RESULTS);
        })
    ).subscribe();
  }
}
