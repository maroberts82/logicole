import {Component, OnDestroy, OnInit} from '@angular/core';
import {Site} from '../../../real-property/models/site.model';
import {FacilitySummary} from '../../../real-property/models/facility-summary.model';
import {WorkOrdersService} from '../../services/work-orders.service';
import {finalize, takeUntil} from 'rxjs/operators';
import {WorkOrdersApiService} from '../../services/work-orders-api.service';
import {Subject} from 'rxjs';
import {UtilService} from '../../../../services/util.service';
import {WorkOrder} from '../../models/work-order.model';
import {StateNavigationService} from '../../../../services/state-navigation.service';
import {RouteConstants} from '@lc-constants/*';
import {NotificationService} from '@lc-services/*';
import {CdkDragDrop, moveItemInArray} from '@angular/cdk/drag-drop';
import {WorkOrderPrioritizationStateService} from '../../services/work-order-prioritization-state.service';

@Component({
  selector: 'lc-work-order-manage-priority',
  templateUrl: './work-order-prioritization.component.html',
  styleUrls: ['./work-order-prioritization.component.scss']
})
export class WorkOrderPrioritizationComponent implements OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public isLoadingSites: boolean;
  public siteOptions: Site[] = [];
  public selectedSite: Site;
  public selectedSiteName: string;

  public isLoadingFacilities: boolean;
  public facilityOptions: FacilitySummary[] = [];
  public selectedFacility: FacilitySummary;

  public priorityGroupIdSelected: string;
  public classificationTypeOptions: any[];
  public classificationTypeIdSelected: string;

  public workOrders: WorkOrder[] = [];

  constructor(private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              private utilService: UtilService,
              private workOrderApiService: WorkOrdersApiService,
              private workOrderPrioritizationStateService: WorkOrderPrioritizationStateService,
              public workOrderService: WorkOrdersService) {
  }

  public ngOnInit(): void {
    this.workOrderService.loadPriorityGroupOptions().pipe(
      takeUntil(this.destroy$)
    ).subscribe();
    this.workOrderService.loadClassificationOptions().pipe(
      takeUntil(this.destroy$)
    ).subscribe(() => {
      this.classificationTypeOptions = this.workOrderService.classificationTypeOptions.filter(option => option.text !== 'Recurring Work');
    });
    this.determineState();
  }

  public ngOnDestroy(): void {
    if (this.navigationService.isCurrentState(RouteConstants.WORK_ORDER_DETAILS.name)) {
      this.saveState();
    } else {
      this.workOrderPrioritizationStateService.clear();
    }
  }

  private loadSiteOptions(): void {
    this.isLoadingSites = true;
    this.siteOptions = [];
    this.workOrderApiService.getAllSites().pipe(
      takeUntil(this.destroy$),
      finalize(() => this.isLoadingSites = false)
    ).subscribe(sites => {
      if (!this.utilService.isArrayNullOrEmpty(sites)) {
        this.siteOptions = this.utilService
          .sortResults(sites.filter(site => site.isRecordActive), 'name', true)
          .map(site => {
            return {
              ...site,
              displayName: site.rpsuid + ' - ' + site.name
            };
        });
      }
    });
  }

  private loadFacilityOptions(rpsuid: string): void {
    this.isLoadingFacilities = true;
    this.facilityOptions = [];
    this.workOrderApiService.getActiveFacilitiesBySiteUid(rpsuid).pipe(
      takeUntil(this.destroy$),
      finalize(() => this.isLoadingFacilities = false)
    ).subscribe(facilities => {
      this.facilityOptions = this.utilService
        .sortResults(facilities, 'name', true)
        .map( facility => {
          return {
            ...facility,
            displayName: facility.facilityNumber + ' - ' + facility.name
          };
        });
    });
  }

  public onSiteSelected(site: Site): void {
    this.selectedSite = site;
    if (site) {
      this.selectedSiteName = this.selectedSite.name;
      this.selectedFacility = null;
      this.loadFacilityOptions(site.rpsuid);
    } else {
      this.selectedFacility = null;
      this.facilityOptions = null;
    }
  }

  public onFacilitySelected(facility: FacilitySummary): void {
    this.selectedFacility = facility;
    this.loadWorkOrders();
  }

  public loadWorkOrders(): void {
    if (this.selectedFacility && this.priorityGroupIdSelected && this.classificationTypeIdSelected) {
      this.workOrderService.getWorkOrdersForPrioritization(this.selectedFacility.id, this.priorityGroupIdSelected, this.classificationTypeIdSelected).pipe(
        takeUntil(this.destroy$)
      ).subscribe(workOrders => {
        this.workOrders = workOrders;
      });
    }
  }

  public trackById(index: number, workOrder: WorkOrder): string {
    return workOrder.id;
  }

  public onSave(): void {
    this.workOrderService.updateWorkOrderPriorityOrder(this.workOrders).pipe(
      takeUntil(this.destroy$)
    ).subscribe(() => {
      this.loadWorkOrders();
      this.notificationService.successMsg('Work Order Priority saved successfully');
    });
  }

  public onResetOrder(): void {
    this.loadWorkOrders();
  }

  public viewWorkOrder($event: MouseEvent, workOrder: WorkOrder): void {
    $event.preventDefault();
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.WORK_ORDER_DETAILS, {id: workOrder.id});
  }

  public workOrderDropped(event: CdkDragDrop<string[]>): void {
    moveItemInArray(this.workOrders, event.previousIndex, event.currentIndex);
  }

  private determineState(): void {
    if (this.navigationService.isPreviousState(RouteConstants.WORK_ORDER_DETAILS.name)) {
      this.restoreState();
    } else {
      this.loadSiteOptions();
    }
  }

  private saveState(): void {
    this.workOrderPrioritizationStateService.selectedSite = this.selectedSite;
    this.workOrderPrioritizationStateService.selectedFacility = this.selectedFacility;
    this.workOrderPrioritizationStateService.priorityGroupIdSelected = this.priorityGroupIdSelected;
    this.workOrderPrioritizationStateService.classificationTypeIdSelected = this.classificationTypeIdSelected;
    this.workOrderPrioritizationStateService.workOrders = this.workOrders;
  }

  private restoreState(): void {
    this.selectedSite = this.workOrderPrioritizationStateService.selectedSite;
    this.selectedSiteName = this.selectedSite && this.selectedSite.name || '';
    const rpsuid = this.selectedSite && this.selectedSite.rpsuid || '';
    this.selectedFacility = this.workOrderPrioritizationStateService.selectedFacility;
    this.priorityGroupIdSelected = this.workOrderPrioritizationStateService.priorityGroupIdSelected;
    this.classificationTypeIdSelected = this.workOrderPrioritizationStateService.classificationTypeIdSelected;
    this.workOrders = this.workOrderPrioritizationStateService.workOrders;
    this.loadSiteOptions();
    this.loadFacilityOptions(rpsuid);
  }
}
