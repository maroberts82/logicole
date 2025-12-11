import {Component, Input, OnChanges, OnDestroy, OnInit, SimpleChanges, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {WorkOrdersService} from '../../services/work-orders.service';
import {Impact} from '../../models/impact.model';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcExportSettings} from '@lc-common-components';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {UtilService} from '../../../../services/util.service';
import {PermissionService} from '../../../../services/permission.service';
import {DatePipe} from '@angular/common';
import {WorkOrder} from '../../models/work-order.model';

@Component({
  selector: 'lc-work-order-impacts',
  templateUrl: './work-order-impacts.component.html'
})
export class WorkOrderImpactsComponent implements OnInit, OnChanges, OnDestroy {

  @Input()
  public workOrder: WorkOrder;
  private destroy$: Subject<boolean> = new Subject<boolean>();
  public displayImpacts: Array<Impact> = [];
  public dateTimeFormat: string = 'yyyy-MM-ddTHH:mm:ss';

  @ViewChild(LcDataWrapperComponent)
  private impactsDataWrapperComponent: LcDataWrapperComponent;

  private impactsExportSettings: LcExportSettings = {
    generateHeaders: true,
    fileName: 'workOrderImpacts',
    columns: [
      {fieldName: 'reasonRef.name', header: 'Impact Reason'},
      {fieldName: 'typeRef.name', header: 'Impact Type'},
      {fieldName: 'startDateDisplay', header: 'Start Date/Time'},
      {fieldName: 'endDateDisplay', header: 'End Date/Time'},
      {fieldName: 'durationDisplay', header: 'Duration'},
      {fieldName: 'impactAreaDisplay', header: 'Impact Areas'},
      {fieldName: 'impactOccupantDisplay', header: 'Impact Occupants'}
    ]
  };

  public impactDataWrapperSettings: LcDataWrapperSettings = {
    id: 'impactDataWrapper',
    title: '',
    dataFields: [
      {label: 'Impact Reason', name: 'reasonRef.name', sortable: true, filterable: true, exportable: true},
      {label: 'Impact Type', name: 'typeRef.name', sortable: true, filterable: true, exportable: true},
      {label: 'Start Date/Time', name: 'startDate', sortable: true, filterable: true, exportable: true},
      {label: 'End Date/Time', name: 'endDate', sortable: true, filterable: true, exportable: true},
      {label: 'Duration', name: 'durationDisplay', sortable: false, filterable: false, exportable: true},
      {label: 'Impact Areas', name: 'impactAreaDisplay', sortable: true, filterable: true, exportable: true},
      {label: 'Impact Occupants', name: 'impactOccupantDisplay', sortable: true, filterable: true, exportable: true}
    ],
    headerButtons: [],
    isInnerObject: true,
    paginationSettings: {
      itemsPerPage: 10
    },
    exportSettings: this.impactsExportSettings,
    showRefresh: true
  };

  constructor(public workOrdersService: WorkOrdersService,
              private notificationService: NotificationService,
              private permissionService: PermissionService,
              private utilService: UtilService,
              private navigationService: StateNavigationService,
              private datePipe: DatePipe) {
  }

  public ngOnInit(): void {
    this.prepare();
    this.workOrdersService.loadImpactTypeOptions().pipe(
      takeUntil(this.destroy$)
    ).subscribe();
    this.workOrdersService.loadImpactReasonOptions().pipe(
      takeUntil(this.destroy$)
    ).subscribe();

    this.utilService.subscribeToRefresh(this.destroy$,
      this.workOrdersService.updateImpacts$,
      this.onRefreshImpacts.bind(this));
  }

  public ngOnChanges(changes: SimpleChanges) {
    if (changes && changes.workOrder) {
      this.prepare();
    }
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private prepare(): void {
    this.populateImpacts();
    this.workOrdersService.loadZones(this.workOrder.facilityRef.id).pipe(takeUntil(this.destroy$)).subscribe();
  }

  public onImpactsDisplayUpdated(impacts: Impact[]): void {
    if (impacts) {
      this.displayImpacts = impacts.length ? impacts : [];
    }
  }

  public onRefreshImpacts(): void {
    if (this.workOrder.id) {
      this.workOrdersService.findById(this.workOrder.id).pipe(
        takeUntil(this.destroy$)
      ).subscribe(workOrder => {
        this.populateImpacts();
      });
    }
  }

  private populateImpacts(): void {
    this.displayImpacts = this.mapFieldsForExport(this.workOrder.impacts);
    if (this.impactsDataWrapperComponent && this.impactsDataWrapperComponent.populateDataList) {
      this.impactsDataWrapperComponent.populateDataList(this.displayImpacts);
    }
  }

  private mapFieldsForExport(impacts: Impact[]): Impact[] {
    return impacts.map(impact => {
      return {
        ...impact,
        ['typeRef.name']: this.utilService.isNullOrEmpty(impact.typeRef?.name) ? '' : impact.typeRef.name,
        ['reasonRef.name']: this.utilService.isNullOrEmpty(impact.reasonRef?.name) ? '' : impact.reasonRef.name,
        startDateDisplay: this.utilService.isNullOrEmpty(impact.startDate) ? '' : this.datePipe.transform(impact.startDate, this.dateTimeFormat),
        endDateDisplay: this.utilService.isNullOrEmpty(impact.endDate) ? '' : this.datePipe.transform(impact.endDate, this.dateTimeFormat),
        impactAreaDisplay: (impact.impactAreas?.length || 0),
        impactOccupantDisplay: (impact.impactOccupants?.length || 0),
        durationDisplay: this.utilService.formatDatetimeDuration(this.utilService.calculateDatetimeDuration(impact.startDate, impact.endDate))
      };
    });
  }

  public onEditImpact(impact: Impact): void {
    this.workOrdersService.currentImpact = this.utilService.deepCopy(impact);
    this.workOrdersService.displayImpactDetails = true;
  }
}
