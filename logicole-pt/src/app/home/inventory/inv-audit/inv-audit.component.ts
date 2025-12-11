import {Component, OnInit, ViewChild} from '@angular/core';
import {LoggerService} from 'app/services/logger/logger.service';
import {InvAuditsService} from './services/inv-audits.service';
import {StateNavigationService} from 'app/services/state-navigation.service';
import {RouteConstants} from '@lc-constants/*';
import {LoginService} from '@lc-services/*';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {InvAudit} from './models/inv-audit.model';
import {LocationService} from '../services/location.service';
import { Subject } from 'rxjs';
import { takeUntil } from 'rxjs/operators';

@Component({
  selector: 'lc-inv-audit',
  templateUrl: './inv-audit.component.html'
})
export class InvAuditComponent implements OnInit {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  @ViewChild('inventoryAuditWrapperComponent', { static: true })
  public inventoryAuditWrapperComponent: LcDataWrapperComponent;

  public wrapperSettings: LcDataWrapperSettings = {
    id: 'inventoryAuditWrapper',
    title: 'Inventory Audits',
    dataFields: [
      {name: 'controlNumber', label: 'Inventory Control Number', sortable: true, filterable: true, exportable: true},
      {name: 'inventoryOwnerRef.name', label: 'Customer Name', sortable: true, filterable: true, exportable: true},
      {name: 'auditTypeRef.name', label: 'Type', sortable: true, filterable: true, exportable: true},
      {name: 'supervisorPoc.firstName', label: 'Supervisor First Name', sortable: true, filterable: true, exportable: true},
      {name: 'supervisorPoc.lastName', label: 'Supervisor Last Name', sortable: true, filterable: true, exportable: true},
      {name: 'scheduledStartDate', label: 'Scheduled Start', sortable: true, filterable: true, exportable: true},
      {name: 'countMethod', label: 'Count Method', sortable: true, filterable: true, exportable: true},
      {name: 'isOfficial', label: 'Official', sortable: true, filterable: true, exportable: true},
      {name: 'auditStatusRef.name', label: 'Status', sortable: true, filterable: true, exportable: true},

    ],
    exportSettings: {
      columns: [
        {header: 'Inventory Control Number', fieldName: 'controlNumber' },
        {header: 'Customer fieldName', fieldName: 'inventoryOwnerRef.fieldName' },
        {header: 'Type', fieldName: 'auditTypeRef.fieldName' },
        {header: 'Supervisor First Name', fieldName: 'supervisorPoc.firstName'},
        {header: 'Supervisor Last Name', fieldName: 'supervisorPoc.lastName' },
        {header: 'Scheduled Start', fieldName: 'scheduledStartDate' },
        {header: 'Count Method', fieldName: 'countMethod' },
        {header: 'Official', fieldName: 'isOfficial' },
        {header: 'Status', fieldName: 'auditStatusRef.fieldName' },



      ],
      generateHeaders: true,
      fileName: 'Physical_Inventory',
      exportAsExcelCsv: false
    },
    paginationSettings: {
      itemsPerPage: 10
    }
  };


  constructor(private logger: LoggerService,
              private navigationService: StateNavigationService,
              public invAuditsService: InvAuditsService,
              private loginService: LoginService,
              private locationService: LocationService) {
  }

  public ngOnInit() {
    this.locationService.getCurrentUserInventorySystem()
      .pipe(takeUntil(this.destroy$))
      .subscribe((invOwner) => {
        this.locationService.setSelectedSystem(invOwner);
        if (invOwner) {
          this.getAudits();
        }
      });
  }

  private getAudits(): void {
    this.invAuditsService.refreshInventoryAudits();
  }

  public lcOnRefresh(refresh: string) {
    this.logger.debug(`refreshClick > ${refresh}`);
    this.getAudits();
  }

  public createNewScheduledAudit(): void {
    this.navigationService.navigateTo(RouteConstants.INVENTORY_AUDIT_SCHEDULED_CREATE);
  }

  public lcGridGoToRowDetails(row) {
    // this.logger.debug(`row = ${JSON.stringify(row)}`);
    this.invAuditsService.setSelectedAudit(row);
    if (row.auditStatusRef.name === 'Scheduled') {
      this.navigationService.navigateTo(RouteConstants.INVENTORY_AUDIT_SCHEDULED_DETAILS);
    } else if (row.auditStatusRef.name === 'In Progress') {
      this.navigationService.navigateTo(RouteConstants.INVENTORY_AUDIT_INPROGRESS_DETAILS);
    } else if (row.auditStatusRef.name === 'Research') {
      this.navigationService.navigateTo(RouteConstants.INVENTORY_AUDIT_RESEARCH_DETAILS);
    } else if (row.auditStatusRef.name === 'Finalize') {
      this.navigationService.navigateTo(RouteConstants.INVENTORY_AUDIT_FINALIZE_DETAILS);
    } else if (row.auditStatusRef.name === 'Complete') {
      this.navigationService.navigateTo(RouteConstants.INVENTORY_AUDIT_COMPLETED_DETAILS);
    } else if (row.auditStatusRef.name === 'Canceled') {
      this.navigationService.navigateTo(RouteConstants.INVENTORY_AUDIT_CANCELLED_DETAILS);
    }
  }

  public trackInventoryAudits(index: number, record: InvAudit) {
    return record.id;
  }

  public populateDataWrapper() {
    this.inventoryAuditWrapperComponent.populateDataList(this.invAuditsService.invAudits);
  }

  public dataDisplayUpdated(data: InvAudit[]): void {
    if (data && data.length > 0) {
      this.invAuditsService.invAudits = data || [];
    }
  }


}
