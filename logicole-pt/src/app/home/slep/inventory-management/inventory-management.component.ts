import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {SlepApiService} from '../services/slep-api.service';
import {InventoryManagementStateService} from './services/inventory-management-state.service';
import {InventoryManagementApiService} from './services/inventory-management-api.service';
import {SlepSite} from '../models/slep-site';
import {SiteManagementApiService} from '../site-management/services/site-management-api.service';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcHeaderButton} from '@lc-common-components';
import {Subscription} from 'rxjs';
import {PermissionService} from '../../../services/permission.service';

@Component({
  selector: 'app-inventory-management',
  templateUrl: './inventory-management.component.html',
  styleUrls: ['./inventory-management.component.scss']
})
export class InventoryManagementComponent implements OnInit, OnDestroy {

  public collapsed: boolean = false;

  public serviceAgencyList: Array<string> = [];
  public dodServiceAgencyList: Array<string> = [];
  public selectedServiceAgencies: Array<string> = [];
  public serviceAgencyFilterValue: string = '';

  public dodaacList: Array<SlepSite> = [];
  public selectedDodaacIds: Array<string> = [];
  public dodaacFilterValue: string = '';
  public userHasMoreThanOneDodaac: boolean = false;
  public isSlepAccessGranted: boolean;
  public hasEditPermission: boolean;
  public hasSelectServiceAgencyPermission: boolean;

  @ViewChild('inventoryManagementDataWrapper')
  public inventoryManagementDataWrapper: LcDataWrapperComponent;
  public inventoryManagementDataWrapperSettings: LcDataWrapperSettings = {
    id: 'inventoryManagementDataWrapper',
    title: 'Inventory Management - View',
    titleIcon: 'fas fa-boxes',
    dataFields: [
      {name: 'dodaacId', label: 'DoDAAC', filterable: true, sortable: true, exportable: true},
      {name: 'status', label: 'Lot Status', filterable: true, sortable: true, exportable: true},
      {name: 'nsn', label: 'NSN', filterable: true, sortable: true, exportable: true},
      {name: 'nomenclature', label: 'Nomenclature', filterable: true, sortable: true, exportable: true},
      {name: 'lotNum', label: 'Lot Number', filterable: true, sortable: true, exportable: true},
      {name: 'manufacturer', label: 'Manufacturer', filterable: true, sortable: true, exportable: true},
      {name: 'ohQuantity', label: 'Quantity', filterable: true, sortable: true, exportable: true},
      {name: 'unitOfIssueCode', label: 'Unit of Issue Code', filterable: true, sortable: true, exportable: true},
      {name: 'unitOfIssueQty', label: 'Unit of Issue Quantity', filterable: true, sortable: true, exportable: true},
      {name: 'ndc', label: 'NDC', filterable: true, sortable: true, exportable: true},
      {name: 'origExpDate', label: 'Original Expiration Date', filterable: true, sortable: true, exportable: true},
      {name: 'expDate', label: 'Current Expiration Date', filterable: true, sortable: true, exportable: true},
      {name: 'recentProjectId', label: 'Most Recent Project ID', filterable: true, sortable: true, exportable: true},
      {name: 'comment', label: 'Comments', filterable: true, sortable: true, exportable: true},
      {name: 'updatedDate', label: 'Updated Date', filterable: true, sortable: true, exportable: true}
    ],
    paginationSettings: {
      itemsPerPage: 20
    },
    sortSettings: {
      sortFields: [
        {name: 'dodaacId', label: 'DoDAAC'},
        {name: 'status', label: 'Lot Status'},
        {name: 'nsn', label: 'NSN'},
        {name: 'nomenclature', label: 'Nomenclature'},
        {name: 'lotNum', label: 'Lot Number'},
        {name: 'manufacturer', label: 'Manufacturer'},
        {name: 'ohQuantity', label: 'Quantity'},
        {name: 'unitOfIssueCode', label: 'Unit of Issue Code'},
        {name: 'unitOfIssueQty', label: 'Unit of Issue Quantity'},
        {name: 'ndc', label: 'NDC'},
        {name: 'origExpDate', label: 'Original Expiration Date'},
        {name: 'expDate', label: 'Current Expiration Date'},
        {name: 'recentProjectId', label: 'Most Recent Project ID'},
        {name: 'comment', label: 'Comments'},
        {name: 'updatedDate', label: 'Updated Date'}
      ]
    },
    headerButtons: [],
    exportSettings: {
      columns: [
        {
          header: 'DoDAAC',
          fieldName: 'dodaacId'
        },
        {
          header: 'Lot Status',
          fieldName: 'status'
        },
        {
          header: 'NSN',
          fieldName: 'nsn'
        },
        {
          header: 'Nomenclature',
          fieldName: 'nomenclature'
        },
        {
          header: 'Lot Number',
          fieldName: 'lotNum'
        },
        {
          header: 'Manufacturer',
          fieldName: 'manufacturer'
        },
        {
          header: 'Quantity',
          fieldName: 'ohQuantity'
        },
        {
          header: 'Unit of Issue Code',
          fieldName: 'unitOfIssueCode'
        },
        {
          header: 'Unit of Issue Quantity',
          fieldName: 'unitOfIssueQty'
        },
        {
          header: 'NDC',
          fieldName: 'ndc'
        },
        {
          header: 'Original Expiration Date',
          fieldName: 'origExpDateFormatForCsv'
        },
        {
          header: 'Current Expiration Date',
          fieldName: 'expDateFormatForCsv'
        },
        {
          header: 'Most Recent Project ID',
          fieldName: 'recentProjectId'
        },
        {
          header: 'Comments',
          fieldName: 'comment'
        },
        {
          header: 'Updated Date',
          fieldName: 'updatedDateFormatForCsv'
        }
      ],
      fileName: 'slepInventory'
    },
    showRefresh: true
  };

  private editInventoryHeaderButton: LcHeaderButton = {
    actionId: 'goToEditInventoryButton',
    text: 'Edit Inventory',
    icon: 'fas fa-pencil-alt',
    tooltipSettings: {
      text: 'Update inventory quantities for NSN/lot numbers entered in SLEP for DoDAACs.  Add, edit, or remove comments.',
      placement: 'right',
      ariaLabel: 'Update inventory quantities for NSN/lot numbers entered in SLEP for DoDAACs.  Add, edit, or remove comments.'
    }
  };

  public inventoryData: any[] = [];
  private gridDataSubscription: Subscription;

  constructor(private inventoryManagementApiService: InventoryManagementApiService,
              public inventoryManagementStateService: InventoryManagementStateService,
              private loggerService: LoggerService,
              private notificationService: NotificationService,
              private permissionService: PermissionService,
              private siteManagementApiService: SiteManagementApiService,
              private slepApiService: SlepApiService,
              private stateNavigationService: StateNavigationService) {
    this.inventoryManagementStateService.selectedDodaacIds = [];
    this.selectedDodaacIds = [];
  }

  public ngOnInit(): void {
    this.slepApiService.getUser().subscribe(user => {
      this.isSlepAccessGranted = this.permissionService.checkElements(ElementConstants.SLEP_ACCESS_GRANTED) || user['slepUserProfile'] != null;

      if (this.isSlepAccessGranted) {
        this.hasEditPermission = this.permissionService.checkElements(ElementConstants.SLEP_INVENTORY_MANAGE);
        if (this.hasEditPermission) {
          this.inventoryManagementDataWrapperSettings.headerButtons.push(this.editInventoryHeaderButton);
        }
        this.hasSelectServiceAgencyPermission = this.permissionService.checkElements(ElementConstants.SLEP_SELECT_SERVICE_AGENCY);
        this.initServiceAgencyList();
        this.initDoDServiceAgencyList();
        this.initDodaacList();

        this.inventoryManagementStateService.retrieveGridData();
        this.gridDataSubscription = this.inventoryManagementStateService.gridData$.subscribe(data => {
          this.inventoryManagementDataWrapper.populateDataList(data);
        });
      }
    });
  }

  public goBack(): void {
    this.stateNavigationService.back();
  }

  public goToEditInventory(): void {
    this.stateNavigationService.navigateToState(RouteConstants.SLEP_EDIT_INVENTORY);
  }

  public initServiceAgencyList(): void {
    this.siteManagementApiService.getInventoryServiceAgencyList().subscribe(result => {
      this.serviceAgencyList = result;
    });
  }

  public initDoDServiceAgencyList(): void {
    this.slepApiService.getServiceAgencyList(true).subscribe(result => {
      for (let i = 0; i < result.length; i++) {
        this.dodServiceAgencyList.push(result[i].customerId);
      }
    });
  }

  public initDodaacList(): void {
    this.siteManagementApiService.getDoDAACList(this.selectedServiceAgencies, [], [true], true).subscribe(result => {
      this.dodaacList = result;
      if (this.dodaacList.length > 1) {
        this.userHasMoreThanOneDodaac = true;
      }

      // Make sure old selections are kept if they are still in the DoDAAC list and removed otherwise
      const newSelectedDodaacIds: Array<string> = [];
      for (let i: number = 0; i < this.selectedDodaacIds.length; i++) {
        for (let j: number = 0; j < this.dodaacList.length; j++) {
          if (this.selectedDodaacIds[i] === this.dodaacList[j].dodaacId) {
            newSelectedDodaacIds.push(this.selectedDodaacIds[i]);
            break;
          }
        }
      }
      this.selectedDodaacIds = newSelectedDodaacIds;
    });
  }

  public toggleAllServiceAgencies(select: boolean): void {
    if (select) {
      this.selectedServiceAgencies = this.serviceAgencyList;
    } else {
      this.selectedServiceAgencies = [];
    }

    this.initDodaacList();
  }

  public toggleAllDoDServiceAgencies(select: boolean): void {
    if (select) {
      this.selectedServiceAgencies = this.dodServiceAgencyList;
    } else {
      this.selectedServiceAgencies = [];
    }

    this.initDodaacList();
  }

  public toggleAllDodaacs(select: boolean): void {
    if (select) {
      this.selectedDodaacIds = [];
      for (let i = 0; i < this.dodaacList.length; i++) {
        this.selectedDodaacIds.push(this.dodaacList[i].dodaacId);
      }
    } else {
      this.selectedDodaacIds = [];
    }
  }

  public applyFilterSelections(): void {
    if (this.selectedDodaacIds.length === 0) {
      // If no DoDAACs are selected, use all by default
      this.inventoryManagementStateService.selectedDodaacIds = [];

      for (let i = 0; i < this.dodaacList.length; i++) {
        this.inventoryManagementStateService.selectedDodaacIds.push(this.dodaacList[i].dodaacId);
      }
    } else {
      this.inventoryManagementStateService.selectedDodaacIds = this.selectedDodaacIds;
    }

    this.inventoryManagementStateService.retrieveGridData();
  }

  public trackById(index: number, record: any): string {
    return record.id;
  }

  public ngOnDestroy(): void {
    if (this.gridDataSubscription && !this.gridDataSubscription.closed) {
      this.gridDataSubscription.unsubscribe();
    }
  }

}
