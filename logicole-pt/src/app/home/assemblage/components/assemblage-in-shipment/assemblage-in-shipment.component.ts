import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {NotificationService} from '@lc-services/*';
import {Attachment, OrganizationRef} from '@lc-app-models';
import {finalize, takeUntil, tap} from 'rxjs/operators';
import {AssemblageApiService} from '../../services/assemblage-api.service';
import {Subject} from 'rxjs';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {Assemblage} from '../../models/assemblage.model';
import {TextValue} from '../../../../models/text-value.model';
import {Scope} from '../../models/scope.model';
import {Managed} from '../../models/managed.model';
import {BuyerRef} from '../../../order/models/buyer-ref.model';
import {AssemblageFinanceData} from '../../models/assemblage-finance-data.model';
import {FundingNodeRef} from '../../../finance/models/funding-node-ref.model';
import {UtilService} from '../../../../services/util.service';
import {AssemblageLookupApiService} from '../../services/assemblage-lookup-api.service';
import {AssemblageShipmentApiService} from '../../services/assemblage-shipment-api.service';
import {MaintenanceActivityApiService} from '../../../maintenance/maintenance-activity/services/maintenance-activity-api.service';
import {MaintenanceActivity} from '@lc-maintenance-activity-models';
import {NgForm} from '@angular/forms';
import {AllowanceUploadService} from '../../services/allowance-upload.service';
import {Inventory} from '../../models/inventory.model';
import {AssemblageInventoryCycleService} from '../../services/assemblage-inventory-cycle.service';

@Component({
  selector: 'lc-assemblage-in-shipment',
  templateUrl: './assemblage-in-shipment.component.html'
})
export class AssemblageInShipmentComponent implements OnInit, OnDestroy {
  @ViewChild('assemblageInShipmentForm') public assemblageInShipmentForm: NgForm;

  public maxFileSize: number;
  public attachments: Attachment[];
  public documentTypes: String[];
  public assemblagesToImport: Assemblage[];
  public isAllFilesUploaded: boolean = false;
  public isAllSelected: boolean;
  public instancesLoading: boolean = false;
  public scopeOptions: TextValue[] = [];
  public loadingScope: boolean = false;
  public scope: Scope[];
  public selectedScope: string;
  public selectedManaged: string;
  public selectedCustomer: string;
  public selectedCustomerNodeRef: OrganizationRef;
  public selectedMaintenanceActivity: string;
  public selectedProjectCode: string;
  public loadingManaged: boolean = false;
  public managedOptions: TextValue[] = [];
  public managedOptionsDisplayed: TextValue[] = [];
  public managed: Managed[];
  public expenseCenterOptions: TextValue[] = [];
  public maintenanceActivityOptions: TextValue[] = [];
  public loadingExpenseCenter: boolean = false;
  public expenseCenters: FundingNodeRef[] = [];
  public loadingMaintenanceActivities: boolean = false;
  public maintenanceActivities: MaintenanceActivity[] = [];
  public customerOptions: TextValue[] = [];
  public selectedFundingNodeRef: FundingNodeRef;
  public loadingCustomer: boolean = false;
  public selectedExpenseCenter: FundingNodeRef;
  public selectedFinanceData: AssemblageFinanceData;
  public financeData: AssemblageFinanceData[];
  public customer: BuyerRef[];
  public fileNames = ['assm_instance.txt', 'assm_inst_item.txt', 'prime_subitem.txt', 'support_item.txt', 'inst_item_dtl.txt', 'assm_weight_cube.txt',
    'item.txt', 'critical.txt', 'deferred.txt', 'device.txt', 'item_destruct.txt', 'itm_spec_rqmt.txt', 'ownership.txt', 'project.txt', 'except.txt',
    'gain_grid.txt', 'med_equip.txt', 'maint_cost.txt', 'maint_data.txt', 'me_notes.txt', 'mtf_sos.txt'];
  public missingFileNames = [];
  public missingFileMessage: string;


  private destroy$: Subject<boolean> = new Subject<boolean>();

  @ViewChild('instancesWrapper')
  public instancesWrapperComponent: LcDataWrapperComponent;
  public instancesWrapperSettings: LcDataWrapperSettings = {
    id: 'assemblageInstancesWrapper',
    title: 'Assemblage To Import',
    showRefresh: false,
    dataFields: [
      {name: 'assemblage', label: 'Assemblage', filterable: true, sortable: true, exportable: true},
      {name: 'associatedOrganizationRef.code', label: 'Associated Organization', filterable: true, sortable: true, exportable: true},
      {name: 'description', label: 'Description', filterable: true, sortable: true, exportable: true},
      {name: 'buildControlNumber', label: 'Build Control Number', filterable: true, sortable: true, exportable: true}
    ],
    headerButtons: [],
    exportSettings: {
      columns: [
        {
          header: 'Assemblage',
          fieldName: 'assemblage'
        },
        {
          header: 'Associated Organization',
          fieldName: 'associatedOrganizationRef.code'
        },
        {
          header: 'Description',
          fieldName: 'description'
        },
        {
          header: 'Build Control Number',
          fieldName: 'buildControlNumber'
        }
      ],
      generateHeaders: true,
      fileName: 'assemblagesToImport',
      exportAsExcelCsv: true
    },
    paginationSettings: {
      itemsPerPage: 10
    }
  };
  public instancesPagingSelections: Array<number> = [5, 10, 25, 50, 100, 200, 500];


  constructor(private notificationService: NotificationService,
              private assemblageInventoryCycleService: AssemblageInventoryCycleService,
              public assemblageApiService: AssemblageApiService,
              public assemblageShipmentApiService: AssemblageShipmentApiService,
              public allowanceUploadService: AllowanceUploadService,
              private assemblageLookupApiService: AssemblageLookupApiService,
              private maintenanceActivityApiService: MaintenanceActivityApiService,
              public utilService: UtilService) {
  }

  ngOnInit(): void {
    this.selectedManaged = 'LOG';
    this.attachments = [];
    this.assemblagesToImport = [];
    this.getMaxFileSize();
    this.loadDropDowns();

    this.missingFileMessage = this.fileNames.toString();
  }

  ngOnDestroy() {
    this.onRemoveAllAttachments();

    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public instancesAllDataUpdated(data: any): void {
    this.assemblagesToImport = data.length ? data : [];
  }

  public instancesDisplayDataUpdated(data: any): void {
    this.assemblagesToImport = data.length ? data : [];
  }

  public getMaxFileSize() {
    this.allowanceUploadService.getMaxFileSize().subscribe(
      (result) => {
        this.maxFileSize = result;
      },
      () => {
        this.notificationService.errorMsg('Error loading page');
      });
  }

  public onAddAttachment(attachment: Attachment) {
    this.attachments.push(attachment);

    this.validateAllFilesGiven();

    if (this.isAllFilesUploaded) {
      // Get assemblage file to parse
      let assmInstanceFile = this.attachments.filter(assmInstance => assmInstance.fileRef.uploadedFileName.toLowerCase() === 'assm_instance.txt');

      this.assemblageShipmentApiService.getAssemblagesForInShipmentFile(assmInstanceFile[0].fileRef.fileId).pipe(
        takeUntil(this.destroy$))
        .subscribe(response => {
            this.assemblagesToImport = response;
          }
        );
    }
  }

  public onRemoveAttachment(fileId: string): void {
    let assmInstanceFile = this.attachments.filter(assmInstance => assmInstance.fileRef.fileId === fileId);

    if (assmInstanceFile && assmInstanceFile.length > 0) {
      if (assmInstanceFile[0].fileRef.fileSize > 0) {
        this.assemblageShipmentApiService.removeInShipmentFiles([fileId]).pipe(
          takeUntil(this.destroy$))
          .subscribe();
      }
    }

    this.validateAllFilesGiven();
  }

  public onRemoveAllAttachments() {
    let filesToRemove = this.attachments.filter(assmInstance => assmInstance.fileRef.fileSize > 0);

    let fileIds = filesToRemove.map(attachment => attachment.fileRef.fileId);

    this.assemblageShipmentApiService.removeInShipmentFiles(fileIds).pipe(
      takeUntil(this.destroy$))
      .subscribe(response => {
          this.attachments = [];
          this.validateAllFilesGiven();
        }
      );
  }

  private validateAllFilesGiven() {
    this.missingFileNames = [];
    this.fileNames.forEach(fileName => {
      if (!this.attachments.some(file => file.fileRef.uploadedFileName.toLowerCase() === fileName)) {
        this.missingFileNames.push(fileName);
      }
    });

    if (this.missingFileNames.length == 0) {
      this.isAllFilesUploaded = true;
      this.missingFileMessage = '';
    } else {
      this.assemblagesToImport = [];
      this.isAllFilesUploaded = false;
      this.missingFileMessage = this.missingFileNames.toString();
    }
  }

  public onSelectAllSwitchClick(): void {
    this.assemblagesToImport.forEach(group => group['selected'] = this.isAllSelected);
  }

  public setScopeValues(code: string): void {
    this.selectedCustomer = null;
    this.customerOptions = null;
    this.clearExpenseCenters();

    if (code === 'Customer') {
      this.managedOptionsDisplayed = this.managedOptions;
    } else {
      this.managedOptionsDisplayed = new Array(this.managedOptions[1]);
    }

    this.loadCustomerData();
  }

  private clearExpenseCenters() {
    this.selectedExpenseCenter = null;
    this.selectedFinanceData = null;
    this.expenseCenters = [];
    this.expenseCenterOptions = [];
  }

  public loadCustomerData() {
    this.loadingCustomer = true;
    this.assemblageApiService.getCustomersForCurrentUserSite(this.selectedScope)
      .pipe(tap(() => this.loadingCustomer = false),
        takeUntil(this.destroy$))
      .subscribe((buyer: Array<BuyerRef>) => {
        if (buyer) {
          this.customer = this.utilService.sortByName(buyer, 'name');
          this.customerOptions = this.customer.map(type => {
            return {
              text: type.currentNodeRef.name,
              value: type.currentNodeRef.id
            };
          });
        }
      });
  }

  public loadFundData(buyerId: string) {
    this.loadingExpenseCenter = true;
    this.assemblageApiService.getAssemblageFinanceData(buyerId, this.selectedScope === 'LOG')
      .pipe(
        finalize(() => {
          this.loadingExpenseCenter = false;
        }),
        takeUntil(this.destroy$))
      .subscribe(financeData => {
        if (financeData) {
          if (this.selectedScope === 'LOG') {
            this.loadLogOwnedFundData(financeData);
          } else if (this.selectedScope === 'Customer') {
            this.loadCustomerOwnedFundData(financeData);
          }
        }
      }, () => {
        this.notificationService.errorMsg('An error occurred while retrieving funding information for the selected customer.');
        this.expenseCenters = null;
        this.loadingExpenseCenter = false;
      });
  }

  public loadMaintenanceActivities(): void {
    this.loadingMaintenanceActivities = true;
    this.maintenanceActivityApiService.getMaintenanceActivities().pipe(
      takeUntil(this.destroy$),
      finalize(() => this.loadingMaintenanceActivities = false)
    ).subscribe(activities => {
      this.maintenanceActivities = activities;

      if (!this.maintenanceActivities || this.maintenanceActivities.length == 0) {
        let tempMaintenanceActivity = new MaintenanceActivity();
        tempMaintenanceActivity.id = '0';
        tempMaintenanceActivity.serviceName = 'Not Found';
        this.maintenanceActivities.push(tempMaintenanceActivity);
      }

      this.setMaintenanceActivitiesOptions();
    });
  }

  private setMaintenanceActivitiesOptions() {
    this.maintenanceActivityOptions = this.maintenanceActivities.map(maintenanceActivity => {
      return {
        text: maintenanceActivity.serviceName,
        value: maintenanceActivity.id
      };
    });
  }

  private loadLogOwnedFundData(logOwned: AssemblageFinanceData[]) {
    for (let i = 0; i < logOwned.length; i++) {
      this.expenseCenters.push(logOwned[i].direct);
    }
    this.financeData = logOwned;
    this.setExpenseCenterOptions();
  }

  private loadCustomerOwnedFundData(custOwned: AssemblageFinanceData[]) {
    for (let i = 0; i < custOwned.length; i++) {
      for (let j = 0; j < custOwned[i].expenseCenters.length; j++) {
        this.expenseCenters.push(custOwned[i].expenseCenters[j]);
      }
    }
    this.financeData = custOwned;
    this.setExpenseCenterOptions();
  }

  private setExpenseCenterOptions() {
    this.expenseCenterOptions = this.expenseCenters.map(fundingNodeRef => {
      return {
        text: fundingNodeRef.name,
        value: fundingNodeRef.id
      };
    });
  }

  public loadScopeData() {
    this.assemblageLookupApiService.getScopes()
      .pipe(tap(() => this.loadingScope = false),
        takeUntil(this.destroy$))
      .subscribe((scope: Array<Scope>) => {
        if (scope) {
          this.scope = this.utilService.sortByName(scope, 'code');
          this.scopeOptions = this.scope.map(type => {
            return {
              text: type.code,
              value: type.code
            };
          });
        }
      });
  }

  public loadManagedData() {
    this.assemblageLookupApiService.getManaged()
      .pipe(tap(() => this.loadingManaged = false),
        takeUntil(this.destroy$))
      .subscribe((managed: Array<Managed>) => {
        if (managed) {
          this.managed = this.utilService.sortByName(managed, 'code');
          this.managedOptions = this.managed.map(type => {
            return {
              text: type.code,
              value: type.code
            };
          });
        }
        this.managedOptionsDisplayed = this.managedOptions;
      });
  }

  public setFundValues(buyerId: string): void {
    this.clearExpenseCenters();

    const selectedCustomer = this.customer.find(t => t.currentNodeRef.id === buyerId);
    this.selectedCustomerNodeRef = selectedCustomer.currentNodeRef;
    this.loadFundData(buyerId);
  }

  public setFundValuesOnSelect(fundId: string): void {
    const selectedAuthorization = this.expenseCenters.find(t => t.id === fundId);
    this.selectedFundingNodeRef = selectedAuthorization;
    if (this.selectedScope === 'LOG') {
      for (let i = 0; i < this.financeData.length; i++) {
        if (this.financeData[i].direct.id === selectedAuthorization.id) {
          this.selectedFinanceData = this.financeData[i];
        }
      }
    } else if (this.selectedScope === 'Customer') {
      for (let i = 0; i < this.financeData.length; i++) {
        if (this.financeData[i].expenseCenters[0].id === selectedAuthorization.id) {
          this.selectedFinanceData = this.financeData[i];
        }
      }
    }
  }

  private loadDropDowns() {
    this.loadScopeData();
    this.loadManagedData();
    this.loadMaintenanceActivities();
  }

  public importSelectedAssemblages() {
    if (this.isValid()) {
      const inventory = this.getInventory();
      const selectedAssemblages = this.assemblagesToImport.filter(assemblage => assemblage.selected);

      for (let i = 0; i < selectedAssemblages.length; i++) {
        selectedAssemblages[i].customerNodeRef = this.selectedCustomerNodeRef;
        selectedAssemblages[i].expenseCenter = this.selectedFundingNodeRef;
        selectedAssemblages[i].scope = this.selectedScope;
        selectedAssemblages[i].customer = this.selectedCustomer;
        selectedAssemblages[i].managed = this.selectedManaged;
        selectedAssemblages[i].financeData = this.selectedFinanceData;
        selectedAssemblages[i].inventory = inventory;
      }

      this.assemblageShipmentApiService.importExternalAssemblages(selectedAssemblages, this.attachments).subscribe(result => {
        this.notificationService.successMsg('Assemblages Imported Successfully');
        this.assemblagesToImport = this.assemblagesToImport.filter(assemblage => !assemblage.selected);

        if (this.assemblagesToImport.length == 0) {
          this.onRemoveAllAttachments();
        }

      }, () => {
        if (selectedAssemblages.length == 0) {
          this.notificationService.errorMsg('At least one Assemblage must be selected to import.');
        } else {
          this.notificationService.errorMsg('Assemblage Import Error');
        }

      });

    }
  }

  private isValid() {
    let valid: boolean = false;
    if (this.assemblageInShipmentForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.assemblageInShipmentForm));
    } else {
      valid = true;
    }

    return valid;
  }

  private getInventory(): Inventory {
    let inventory: Inventory = new Inventory();
    inventory.cycle = AssemblageInventoryCycleService.INVENTORY_CYCLE_30_DAYS;
    inventory.lastDate = new Date();
    inventory.nextDate = this.assemblageInventoryCycleService.calculateNextInventoryDue(inventory.cycle, inventory.lastDate);
    return inventory;
  }
}
