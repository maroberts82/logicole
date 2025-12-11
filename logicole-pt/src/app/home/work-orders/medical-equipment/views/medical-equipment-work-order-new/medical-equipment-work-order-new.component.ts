import {Component, OnInit, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {WorkOrder} from '../../../models/work-order.model';
import {NgForm} from '@angular/forms';
import {Asset} from '../../../../asset/asset-management/models/asset.model';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {MedicalEquipmentWorkOrderService} from '../../services/medical-equipment-work-order.service';
import {UtilService} from '../../../../../services/util.service';
import {NotificationService} from '@lc-services/*';
import {RouteConstants} from '@lc-constants/*';
import {AssetRef} from '@lc-asset-management-models';
import {finalize, map, takeUntil} from 'rxjs/operators';
import {OrganizationRef} from '@lc-app-models';
import {MedicalEquipmentWorkOrderApiService} from '../../services/medical-equipment-work-order-api.service';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {DmlesDateTimePipe} from '../../../../../pipes/dmles-date-time.pipe';

class EquipmentAssetOption extends AssetRef {
  public displayText: string;

  private buildAssetRefFromAsset(asset: Asset): void {
    this.id = asset.id;
    this.identifier = asset.identifier;
    this.nomenclatureRef = asset.nomenclatureRef;
    if (asset.locationInformation && asset.locationInformation.facilityRef) {
      this.facilityRef = asset.locationInformation.facilityRef;
    }
    if (asset.additionalInformation && asset.additionalInformation.riskFactor) {
      this.riskFactor = asset.additionalInformation.riskFactor;
    }
  }

  private buildDisplayTextFromAsset(asset: Asset): void {
    this.displayText = asset.identifier;

    if (asset.nomenclatureRef) {
      this.displayText += ` // ${asset.nomenclatureRef.nomenclatureCode} ${asset.nomenclatureRef.nomenclatureText}`;

      if (asset.manufacturerRef) {
        this.displayText += ` // ${asset.manufacturerRef.manufacturerName}`;
      }
    }
  }

  constructor(asset: Asset) {
    super();
    this.buildAssetRefFromAsset(asset);
    this.buildDisplayTextFromAsset(asset);
  }
}

@Component({
  selector: 'lc-medical-equipment-work-order-new',
  templateUrl: './medical-equipment-work-order-new.component.html'
})
export class MedicalEquipmentWorkOrderNewComponent implements OnInit {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public pageTitle: string = 'New Work Order';

  private readonly REPAIR_TYPE = 'Repair';
  private readonly ROUTINE_PRIORITY = 'Routine';
  private readonly ONSITE_WORK_LOCATION = 'On Site';

  public workOrder: WorkOrder = new WorkOrder();

  @ViewChild('newWorkOrderForm', {static: true})
  public newWorkOrderForm: NgForm;
  public selectedEquipmentAsset: AssetRef;
  public availableEquipmentAssets: AssetRef[] = [];

  public maxRequestDate: Date;
  public displayWorkOrders: WorkOrder[];
  public isOpenWorkOrders: boolean;
  public isLoadingOpenWorkOrders: boolean;
  public isLoadingWorkOrderTypes: boolean;
  public isLoadingPriorityGroups: boolean;
  public isLoadingWorkLocations: boolean;
  public isLoadingCustomers: boolean;
  public isLoadingEquipment: boolean;

  @ViewChild('workOrdersDataWrapper', {static: true})
  public workOrdersDataWrapper: LcDataWrapperComponent;
  public workOrdersDataWrapperSettings: LcDataWrapperSettings = {
    id: 'workOrdersDataWrapper',
    title: 'Work Orders',
    isInnerObject: false,
    sortSettings: {
      defaultSortField: 'creationDate',
      sortDirection: '-'
    },
    dataFields: [
      {
        name: 'workOrderNumber',
        label: 'Work Order #',
        sortable: true,
        filterable: true,
        exportable: true,
        clickCallback: (record: WorkOrder) => this.viewWorkOrder(record.id)
      },
      {name: 'creationDate', label: 'Creation Date', sortable: true, filterable: true, exportable: true},
      {name: 'ecn', label: 'ECN', sortable: true, filterable: true, exportable: true},
      {name: 'nomenclature', label: 'Nomenclature', sortable: true, filterable: true, exportable: true},
      {name: 'manufacturer', label: 'Manufacturer', sortable: true, filterable: true, exportable: true},
      {name: 'commonModel', label: 'Common Model', sortable: true, filterable: true, exportable: true},
      {name: 'classificationType', label: 'Category', sortable: true, filterable: true, exportable: true},
      {name: 'workOrderType', label: 'Type', sortable: true, filterable: true, exportable: true},
      {name: 'status', label: 'Status', sortable: true, filterable: true, exportable: true},
      {name: 'workLocation', label: 'Work Location', sortable: true, filterable: true, exportable: true},
      {name: 'priority', label: 'Priority', sortable: true, filterable: true, exportable: true},
      {name: 'technician', label: 'Technician', sortable: true, filterable: true, exportable: true},
      {name: 'customer', label: 'Customer', sortable: true, filterable: true, exportable: true},
      {name: 'risk', label: 'Risk', sortable: true, filterable: true, exportable: true},
    ],
    headerButtons: [],
    showRefresh: true,
    paginationSettings: {
      itemsPerPage: 20
    },
    exportSettings: {
      fileName: 'medical-equipment-work-orders',
      exportAsExcelCsv: true
    }
  };

  constructor(private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              private utilService: UtilService,
              public workOrderService: MedicalEquipmentWorkOrderService,
              private workOrderApiService: MedicalEquipmentWorkOrderApiService,
              private dateTimePipe: DmlesDateTimePipe) {
  }

  public ngOnInit(): void {
    this.maxRequestDate = new Date();
    this.setDefaultRequestDate();
    this.loadUnscheduledWorkOrderTypeRefs();
    this.loadPriorityGroupRefs();
    this.loadWorkLocations();
    this.loadCustomers();
    this.loadAvailableEquipmentAssets();
  }

  private setDefaultRequestDate(): void {
    this.workOrder.requestDate = new Date();
  }

  private loadUnscheduledWorkOrderTypeRefs(): void {
    this.isLoadingWorkOrderTypes = true;
    this.workOrderService.loadUnscheduledWorkOrderTypeRefs()
      .pipe(takeUntil(this.destroy$),
        finalize(() => this.isLoadingWorkOrderTypes = false))
      .subscribe(() => this.setDefaultWorkOrderType());
  }

  private setDefaultWorkOrderType(): void {
    this.workOrder.workOrderTypeRef = this.workOrderService.unscheduledWorkOrderTypeRefs.find(workOrderTypeRef => workOrderTypeRef.name === this.REPAIR_TYPE);
  }

  private loadPriorityGroupRefs(): void {
    this.isLoadingPriorityGroups = true;
    this.workOrderService.loadPriorityGroupRefs()
      .pipe(takeUntil(this.destroy$),
        finalize(() => this.isLoadingPriorityGroups = false))
      .subscribe(() => this.setDefaultPriorityGroup());
  }

  private setDefaultPriorityGroup(): void {
    this.workOrder.priorityGroupRef = this.workOrderService.priorityGroupRefs.find(priorityGroupRef => priorityGroupRef.name === this.ROUTINE_PRIORITY);
  }

  private loadWorkLocations(): void {
    this.isLoadingWorkLocations = true;
    this.workOrderService.loadWorkLocations()
      .pipe(takeUntil(this.destroy$),
        finalize(() => this.isLoadingWorkLocations = false))
      .subscribe(() => this.setDefaultWorkLocation());
  }

  private setDefaultWorkLocation(): void {
    this.workOrder.workLocation = this.ONSITE_WORK_LOCATION;
  }

  private loadCustomers(): void {
    this.isLoadingCustomers = true;
    this.workOrderService.loadCustomerRefs()
      .pipe(takeUntil(this.destroy$),
        finalize(() => this.isLoadingCustomers = false))
      .subscribe(() => {
      });
  }

  private loadAvailableEquipmentAssets(): void {
    this.isLoadingEquipment = true;
    this.workOrderService.getAvailableAssets(this.workOrder.medicalEquipmentWrapper.customerRef).pipe(
      takeUntil(this.destroy$),
      finalize(() => this.isLoadingEquipment = false),
      map(assets => assets.map(asset => new EquipmentAssetOption(asset)))
    ).subscribe(values =>
      this.availableEquipmentAssets = this.utilService.sortByName(values, 'displayText')
    );
  }

  public onCustomerChange(selectedCustomer: OrganizationRef) {
    this.resetOpenWorkOrders();
    if (selectedCustomer) {
      this.selectedEquipmentAsset = null;
    }
    this.loadAvailableEquipmentAssets();
    this.checkForOpenWorkOrders();
  }

  private resetOpenWorkOrders(): void {
    this.isOpenWorkOrders = false;
  }

  private checkForOpenWorkOrders(): void {
    const customerId: string = this.workOrder.medicalEquipmentWrapper.customerRef ? this.workOrder.medicalEquipmentWrapper.customerRef.id : '';
    const ecn: string = this.selectedEquipmentAsset ? this.selectedEquipmentAsset.identifier : '';
    this.isLoadingOpenWorkOrders = true;

    if (customerId || ecn) {
      this.workOrderApiService.getOpenWorkOrders(customerId, ecn)
        .pipe(takeUntil(this.destroy$))
        .subscribe(workOrders => this.loadOpenWorkOrders(workOrders));
    }
  }

  private loadOpenWorkOrders(workOrders: WorkOrder[]): void {
    this.isLoadingOpenWorkOrders = false;

    if (workOrders.length > 0) {
      const results = workOrders.map(workOrder => this.mapExtraFields(workOrder));
      this.isOpenWorkOrders = true;
      this.workOrdersDataWrapper.populateDataList(results);
    }
  }

  public onEquipmentChange(selectedEquipment: AssetRef): void {
    this.resetOpenWorkOrders();

    if (selectedEquipment) {
      this.loadAsset(selectedEquipment.id);
    }

    this.checkForOpenWorkOrders();
  }

  private loadAsset(assetId: string): void {
    this.workOrderApiService.getAssetById(assetId)
      .pipe(takeUntil(this.destroy$))
      .subscribe(asset => {
        this.workOrder.medicalEquipmentWrapper.customerRef = this.workOrderService.customerRefs.find(customerRef => customerRef.id === asset.medicalEquipmentAsset.customerRef.id);
      });
  }

  public onCancel(): void {
    this.navigationService.back();
  }

  public onSave(): void {
    if (this.newWorkOrderForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.newWorkOrderForm));
      return;
    }
    if (this.selectedEquipmentAsset) {
      this.workOrder.assetRef = this.selectedEquipmentAsset;
    }

    this.workOrderApiService.createWorkOrder(this.workOrder).pipe(
      takeUntil(this.destroy$)
    ).subscribe(workOrder => {
      this.notificationService.successMsg('Work Order created successfully');
      this.navigationService.navigateToStateWithDataParameters(RouteConstants.MEDICAL_EQUIPMENT_WORK_ORDER_DETAILS, {id: workOrder.id});
    });
  }

  private mapExtraFields(workOrder: WorkOrder) {
    return {
      ...workOrder,
      ecn: workOrder.assetRef ? workOrder.assetRef.identifier : '',
      nomenclature: workOrder.assetRef ? workOrder.assetRef.nomenclatureRef.nomenclatureText : '',
      classificationType: workOrder.classificationTypeRef.name,
      workOrderType: workOrder.workOrderTypeRef.name,
      manufacturer: workOrder.medicalEquipmentWrapper.generalInformation.nameplateManufacturer,
      commonModel: workOrder.medicalEquipmentWrapper.commonModel,
      risk: workOrder.medicalEquipmentWrapper.risk,
      status: (workOrder.workflowState?.currentStep?.name || 'Closed'),
      priority: workOrder.priorityGroupRef.name,
      customer: workOrder.medicalEquipmentWrapper.customerRef ? workOrder.medicalEquipmentWrapper.customerRef.name : '',
      creationDate: this.dateTimePipe.transform(workOrder['_metadata']['createdDate']),
    };
  }

  private viewWorkOrder(workOrderId: string) {
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.MEDICAL_EQUIPMENT_WORK_ORDER_NEW_DETAILS, {id: workOrderId});
  }
}
