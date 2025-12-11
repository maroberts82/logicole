import {AfterContentChecked, Component, OnInit, ViewChild} from '@angular/core';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {SlepApiService} from '../../services/slep-api.service';
import {BsModalRef, BsModalService} from 'ngx-bootstrap/modal';
import {LcSlepModalComponent} from '../../components/lc-slep-modal/lc-slep-modal.component';
import {EditInventoryStateService} from '../services/edit-inventory-state.service';
import {InventoryManagementApiService} from '../services/inventory-management-api.service';
import {InventoryManagementStateService} from '../services/inventory-management-state.service';
import {SiteManagementApiService} from '../../site-management/services/site-management-api.service';
import {SlepNsnStatusService} from '../../services/slep-nsn-status.service';
import {NsnManagementApiService} from '../../nsn-management/services/nsn-management-api.service';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcHeaderButton} from '@lc-common-components';
import {PermissionService} from '../../../../services/permission.service';

@Component({
  selector: 'app-edit-inventory',
  templateUrl: './edit-inventory.component.html',
  styleUrls: ['../inventory-management.component.scss']
})
export class EditInventoryComponent implements OnInit, AfterContentChecked {

  public collapsed: boolean = false;

  public serviceAgencyList: Array<string> = [];
  public selectedServiceAgency: string = '';
  public serviceAgencyFilterValue: string = '';

  public dodaacList: Array<any> = [];
  public selectedDodaac: any = null;
  public dodaacFilterValue: string = '';
  public userHasMoreThanOneDodaac: boolean = false;

  public nsnStatusMap: Map<string, string> = new Map();

  public lastUpdatedDate: Date;
  public markedCurrentDate: Date;
  public isInventoryOutdated: boolean;
  public isSlepAccessGranted: boolean;
  public hasSelectServiceAgencyPermission: boolean;

  public gridLoading: boolean = false;
  @ViewChild('inventoryManagementDataWrapper')
  public inventoryManagementDataWrapper: LcDataWrapperComponent;
  public inventoryManagementDataWrapperSettings: LcDataWrapperSettings = {
    id: 'inventoryManagementDataWrapper',
    title: 'Lots Assigned to Inventory',
    titleIcon: 'fas fa-grip-horizontal',
    dataFields: [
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
  private addLotsToInventoryHeaderButton: LcHeaderButton = {
    actionId: 'goToAddLotsToInventoryButton',
    text: 'Add Lots to Inventory',
    icon: 'fas fa-plus',
    tooltipSettings: {
      text: 'Add additional lots the inventory of the Selected DoDAAC.',
      placement: 'right',
      ariaLabel: 'Add additional lots the inventory of the Selected DoDAAC.'
    }
  };

  public inventoryData: any[] = [];

  private goBackModal: BsModalRef;
  private retrieveGridDataModal: BsModalRef;
  private zeroQuantityModal: BsModalRef;
  private unsavedChangesModal: BsModalRef;
  private certifyInventoryModal: BsModalRef;

  constructor(public editInventoryStateService: EditInventoryStateService,
              private inventoryManagementApiService: InventoryManagementApiService,
              private inventoryManagementStateService: InventoryManagementStateService,
              private loggerService: LoggerService,
              private modalService: BsModalService,
              private notificationService: NotificationService,
              private permissionService: PermissionService,
              private siteManagementApiService: SiteManagementApiService,
              private nsnManagementApiService: NsnManagementApiService,
              private slepService: SlepNsnStatusService,
              private slepApiService: SlepApiService,
              private stateNavigationService: StateNavigationService) {
  }

  public ngOnInit(): void {
    this.editInventoryStateService.reset();
    this.slepApiService.getUser().subscribe(user => {
      this.isSlepAccessGranted = this.permissionService.checkElements(ElementConstants.SLEP_ACCESS_GRANTED) || user['slepUserProfile'] != null;

      if (this.isSlepAccessGranted) {
        this.hasSelectServiceAgencyPermission = this.permissionService.checkElements(ElementConstants.SLEP_SELECT_SERVICE_AGENCY);
        this.inventoryManagementDataWrapperSettings.headerButtons.push(this.addLotsToInventoryHeaderButton);
        this.initServiceAgencyList();
        this.initDodaacList(true);
        this.getNsnStatusMap();
      }
    });
  }

  public ngAfterContentChecked(): void {
    if (this.editInventoryStateService.repopulateNeeded) {
      this.inventoryManagementDataWrapper.resetFilter();
      this.inventoryManagementDataWrapper.populateDataList(this.editInventoryStateService.gridData, this.editInventoryStateService.skipDataSort);
      this.editInventoryStateService.repopulateNeeded = false;
      this.editInventoryStateService.skipDataSort = false;
    }
  }

  public goBack(): void {
    this.stateNavigationService.back();
  }

  public goToInventoryManagement(): void {
    this.inventoryManagementStateService.retrieveGridData();
    this.stateNavigationService.navigateToState(RouteConstants.SLEP_INVENTORY_MANAGEMENT);
  }

  public goToAddLotsToInventory(): void {
    this.stateNavigationService.navigateToState(RouteConstants.SLEP_INVENTORY_ADD_LOTS);
  }

  public initServiceAgencyList(): void {
    this.siteManagementApiService.getInventoryServiceAgencyList().subscribe(result => {
      this.serviceAgencyList = result;
    });
  }

  public initDodaacList(initialLoad?: boolean): void {
    const serviceAgencies: Array<string> = [];
    if (this.selectedServiceAgency.length > 0) {
      serviceAgencies.push(this.selectedServiceAgency);
    }

    this.siteManagementApiService.getDoDAACList(serviceAgencies, [], [true], true).subscribe(
      result => {
        this.dodaacList = result;

        // If this is the initial page load and there is only one DoDAAC, automatically load the grid
        if (initialLoad) {
          if (this.dodaacList.length === 1) {
            this.editInventoryStateService.currentDodaac = this.dodaacList[0];
            this.selectedDodaac = this.editInventoryStateService.currentDodaac;
            this.retrieveGridData();
          } else if (this.dodaacList.length > 1) {
            this.userHasMoreThanOneDodaac = true;
          }
        }
      });
  }

  public openRetrieveGridDataModal(): void {
    if (this.editInventoryStateService.gridHasUnsavedChanges) {
      const initialState = {
        title: 'Unsaved Changes Confirmation',
        body: 'You have unsaved changes. Are you sure you want to continue?',
        buttons: [
          {
            action: 'retrieveGridData',
            text: 'OK',
            class: 'btn btn-primary'
          },
          {
            action: 'retrieveGridData',
            text: 'Cancel',
            class: 'btn btn-default'
          }
        ],
        parent: this
      };
      this.retrieveGridDataModal = this.modalService.show(LcSlepModalComponent, {initialState});
    } else {
      this.inventoryData = [];

      this.retrieveGridData();
    }
  }

  public openZeroQuantityModal(): void {
    let hasZeroQuantity: boolean = false;
    this.editInventoryStateService.gridData.forEach(record => {
      if (record.ohQuantity === 0) {
        hasZeroQuantity = true;
      }
    });

    if (hasZeroQuantity) {
      const initialState = {
        title: 'Zero Quantity Confirmation',
        body: 'There are records in your inventory that have a quantity of 0. If you continue they will be removed. Are you sure you wish to proceed?',
        buttons: [
          {
            action: 'zeroQuantity',
            text: 'OK',
            class: 'btn btn-primary'
          },
          {
            action: 'zeroQuantity',
            text: 'Cancel',
            class: 'btn btn-default'
          }
        ],
        parent: this
      };
      this.zeroQuantityModal = this.modalService.show(LcSlepModalComponent, {initialState});
    } else {
      this.saveChanges();
    }
  }

  public openUnsavedChangesModal(): void {
    if (this.editInventoryStateService.gridHasUnsavedChanges) {
      const initialState = {
        title: 'Unsaved Changes Notification',
        body: 'You have unsaved changes. Please click Save before marking inventory as current.',
        buttons: [
          {
            action: 'unsavedChanges',
            text: 'OK',
            class: 'btn btn-primary'
          }
        ],
        parent: this
      };
      this.unsavedChangesModal = this.modalService.show(LcSlepModalComponent, {initialState});
    } else {
      this.openCertifyInventoryModal();
    }
  }

  public openCertifyInventoryModal(): void {
    const initialState = {
      title: 'Inventory is Current Confirmation',
      body: 'By clicking the \'Yes\' button, you certify the selected DoDAAC\'s inventory has been completely reviewed and is current.',
      buttons: [
        {
          action: 'certifyInventory',
          text: 'OK',
          class: 'btn btn-primary'
        },
        {
          action: 'certifyInventory',
          text: 'Cancel',
          class: 'btn btn-default'
        }
      ],
      parent: this
    };
    this.certifyInventoryModal = this.modalService.show(LcSlepModalComponent, {initialState});
  }

  public retrieveGridData(): void {
    this.gridLoading = true;

    // If user only has 1 DoDAAC, we already set the currentDodaac. So don't set it here.
    if (this.userHasMoreThanOneDodaac) {
      this.editInventoryStateService.currentDodaac = this.selectedDodaac;
    }

    this.inventoryManagementApiService.getInventoryList([this.editInventoryStateService.currentDodaac.dodaacId]).subscribe(
      result => {
        if (result[0] !== undefined) {
          if (result[0].updatedDate !== undefined) {
            this.lastUpdatedDate = new Date(result[0].updatedDate);
          } else {
            this.lastUpdatedDate = null;
          }

          if (result[0].certifiedDate !== undefined) {
            this.markedCurrentDate = new Date(result[0].certifiedDate);
          } else {
            this.markedCurrentDate = null;
          }
        } else {
          this.lastUpdatedDate = null;
          this.markedCurrentDate = null;
        }

        this.checkIfInventoryIsOutOfDate();

        this.editInventoryStateService.gridData = this.inventoryManagementApiService.flattenInventoryData(result);
        this.inventoryManagementDataWrapper.populateDataList(this.editInventoryStateService.gridData);

        // Make a copy of the grid rowData, so we can keep track of the original cell values to determine when there have been changes
        this.editInventoryStateService.originalGridData = this.editInventoryStateService.gridData.map(x => Object.assign({}, x));

        this.editInventoryStateService.gridHasUnsavedChanges = false;

        this.gridLoading = false;
      }
    );
  }

  private saveChanges(): void {
    const notification: string = this.getInventoryValidationError();

    if (!notification) {
      const data: Array<any> = this.inventoryManagementApiService.unflattenInventoryData(this.editInventoryStateService.currentDodaac.dodaacId, this.editInventoryStateService.gridData);

      this.inventoryManagementApiService.editInventory(data).subscribe(() => {
        this.notificationService.successMsg('Your changes have been saved.');
        this.retrieveGridData();
        this.inventoryManagementStateService.retrieveGridData();
      });

    } else {
      this.notificationService.warningMsg(notification);
    }
  }

  private certifyInventory(): void {
    this.inventoryManagementApiService.certifyInventory(this.editInventoryStateService.currentDodaac.dodaacId).subscribe(
      () => {
        this.notificationService.successMsg('Your inventory is now marked as current.');
        this.retrieveGridData();
        this.inventoryManagementStateService.retrieveGridData();
      }
    );
  }

  private getInventoryValidationError(): string {
    if (!this.editInventoryStateService.gridHasUnsavedChanges) {
      return 'No fields have been updated. Please update at least one field.';
    }

    return null;
  }

  private checkIfInventoryIsOutOfDate(): void {
    if (this.markedCurrentDate == null) {
      this.isInventoryOutdated = false;
      return;
    }

    const date1: Date = this.markedCurrentDate;
    const date2: Date = new Date();

    const diff = Math.abs(date1.getTime() - date2.getTime());
    const numberOfDaysBetweenDates = diff / (1000 * 60 * 60 * 24);

    this.isInventoryOutdated = numberOfDaysBetweenDates > 90;
  }

  public getNsnStatusMap(): void {
    this.nsnManagementApiService.getNsnList([], [this.slepService.ACTIVE, this.slepService.TESTABLE]).subscribe(result => {
      for (let i: number = 0; i < result.length; i++) {
        const record: any = result[i];
        this.nsnStatusMap.set(
          record.nsn,
          record.nsnStatus
        );
      }
    });
  }

  public isQuantityEditable(record): boolean {
    return this.nsnStatusMap.get(record['nsn']) === this.slepService.ACTIVE ||
      this.nsnStatusMap.get(record['nsn']) === this.slepService.TESTABLE;
  }

  public isFieldUpdated(record, field): boolean {
    const original = this.editInventoryStateService.originalGridData.find(originalRecord => {
      return originalRecord.nsn.toUpperCase() === record.nsn.toUpperCase() && originalRecord.lotNum.toUpperCase() === record.lotNum.toUpperCase();
    });
    return (original && original[field]) !== (record && record[field]);
  }

  public isNewRecord(record): boolean {
    if ( this.gridLoading ) {
      return false;
    }
    const original = this.editInventoryStateService.originalGridData.find(originalRecord => {
      return originalRecord.nsn.toUpperCase() === record.nsn.toUpperCase() && originalRecord.lotNum.toUpperCase() === record.lotNum.toUpperCase();
    });
    return !original;

  }

  public trackById(index: number, record: any): string {
    return record.id;
  }

}
