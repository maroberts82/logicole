import {Component, OnInit, ViewChild} from '@angular/core';
import {MaintenanceProcedureBulkUpdateService} from '../../services/maintenance-procedure-bulk-update.service';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {Subject} from 'rxjs';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {RouteConstants} from '@lc-constants/*';
import {takeUntil} from 'rxjs/operators';
import {MaintenanceProcedureService} from '../../services/maintenance-procedure.service';
import {MaintenanceProcedureSummary} from '../../models/maintenance-procedure-summary.model';

@Component({
  selector: 'lc-maintenance-procedures-bulk-update-confirm',
  templateUrl: './maintenance-procedures-bulk-update-confirm.component.html'
})
export class MaintenanceProceduresBulkUpdateConfirmComponent implements OnInit {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public fieldsWrapperSettings: LcDataWrapperSettings = {
    id: 'fieldsWrapper',
    title: 'Selected Fields for Bulk Update',
    showRefresh: false,
    isInnerObject: true
  };

  public maintenanceProceduresDataWrapperSettings: LcDataWrapperSettings = {
    id: 'maintenanceProceduresDataWrapper',
    title: 'Maintenance Procedures to Bulk Update',
    dataFields: [
      {label: 'Nomenclature', name: 'nomenclature', sortable: true, filterable: true},
      {label: 'Frequency', name: 'frequency', sortable: true, filterable: true},
      {label: 'Procedure Identifier', name: 'procedureIdentifier', sortable: true, filterable: true},
      {label: 'Shop', name: 'skill', sortable: true, filterable: true},
      {label: 'Facility System', name: 'facilitySystem', sortable: true, filterable: true},
      {label: 'Facility Subsystem', name: 'facilitySubsystem', sortable: true, filterable: true},
      {label: 'Assembly Category', name: 'assemblyCategory', sortable: true, filterable: true},
      {label: 'Managed By', name: 'managedBy', sortable: true, filterable: true},
      {label: 'Status', name: 'isActive', sortable: true, filterable: true}
    ],
    paginationSettings: {
      itemsPerPage: 20
    },
    isInnerObject: true,
    showExport: false
  };

  public maintenancePagingSelections: Array<number> = [25, 50, 100, 200, 500];

  @ViewChild('maintenanceProceduresDataWrapper', {static: true})
  public proceduresDataWrapper: LcDataWrapperComponent;

  constructor(public maintenanceProcedureBulkUpdateService: MaintenanceProcedureBulkUpdateService,
              private maintenanceProcedureService: MaintenanceProcedureService,
              private navigationService: StateNavigationService) {
  }

  public ngOnInit(): void {
  }

  public onBack(): void {
    this.navigationService.back();
  }

  public onConfirm(): void {
    const ids: string[] = [];
    this.maintenanceProcedureBulkUpdateService.maintenanceProcedures.forEach(maintenanceProcedure => ids.push(maintenanceProcedure.id));

    this.maintenanceProcedureBulkUpdateService.bulkUpdateStatus(ids).pipe(
      takeUntil(this.destroy$)
    ).subscribe(() => {
      this.maintenanceProcedureService.refreshMaintenanceProcedures$.next(true);
      this.navigationService.navigateToState(RouteConstants.ASSET_MAINTENANCE_PROCEDURES_BULK_UPDATE_RESULTS);
      this.maintenanceProcedureBulkUpdateService.resetFields();
    });
  }

  public onUpdateDisplayData(data: MaintenanceProcedureSummary[]): void {
    this.maintenanceProcedureBulkUpdateService.displayData = data || [];
  }
}
