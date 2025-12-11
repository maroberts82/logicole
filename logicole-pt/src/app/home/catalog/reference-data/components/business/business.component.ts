import { AfterViewInit, Component, OnDestroy, OnInit, ViewChild } from '@angular/core';
import { Business } from '../../../models/business.model';
import { Subject } from 'rxjs';
import { finalize, takeUntil } from 'rxjs/operators';
import { LcDataWrapperComponent, LcDataWrapperSettings, LcHeaderButton, LcMessageBoxComponent } from '@lc-common-components';
import { BusinessDetailComponent } from './business-detail/business-detail.component';
import { UtilService } from '../../../../../services/util.service';
import { CatalogLookupService } from 'app/home/order/catalog/catalog-search/services/catalog-lookup.service';
import { LoggerService, NotificationService } from '@lc-services/*';
import { ElementConstants } from '@lc-constants/*';
import { PermissionService } from '../../../../../services/permission.service';
import { BusinessApiService } from '../../../services/business-api/business-api.service';
import { MessageBoxConfiguration, MessageBoxIcon } from '@lc-app-models';
import { BusinessMergeComponent } from './business-merge/business-merge.component';
import { MergeBusinessInfo } from "../../../models/merge-business-info.model";

@Component({
  selector: 'lc-business',
  templateUrl: './business.component.html',
  styleUrls: ['./business.scss']
})
export class BusinessComponent implements OnInit, OnDestroy, AfterViewInit {

  private destroy$: Subject<boolean> = new Subject<boolean>();
  public isLoading: boolean = false;
  public businesses: any[];
  public showDetailPanel: boolean = false;
  public showMergePanel: boolean = false;
  public selectedBusiness: Business = new Business();
  public editBusinessName: string = ElementConstants.CATALOG_REFERENCE_DATA_BUSINESS_NAME_UPDATE;
  public searchText: string = '';
  public selectedRows: Array<any> = [];
  public mergeBusinesses: Array<any> = [];
  public mergeBusinessIds: Array<string> = [];

  public maxRecordInfoMessage: string;

  public maxRecordCount: number = 500;
  public totalRecordCount: number;
  public maxResultsMessageBoxConfig: MessageBoxConfiguration = {
    showYesNoButtons: false,
    showOkCancelButtons: false,
    showCloseButton: true,
    useAnimation: true,
    allowEscapeToClose: true,
    icon: MessageBoxIcon.informationIcon,
  };
  @ViewChild('maxResultsMessageBox', {static: true})
  public maxResultsMessageBox: LcMessageBoxComponent;

  @ViewChild('businessDetailComponent', {static: true})
  public businessDetailComponent: BusinessDetailComponent;

  @ViewChild('businessMergeComponent', {static: true})
  public businessMergeComponent: BusinessMergeComponent;

  @ViewChild('businessNameWrapper', {static: true})
  public businessNameWrapperComponent: LcDataWrapperComponent;

  public mergeButton: LcHeaderButton = {
    text: 'Merge',
    actionId: 'mergeSelected',
    icon: 'fa-compress-arrows-alt',
    tooltipSettings: {
      text: 'Click in order to merge the Businesses which are selected below',
      placement: 'right',
      ariaLabel: 'Click in order to merge the Businesses which are selected below'
    },
    isDisabled: true
  };
  public editButton: LcHeaderButton = {
    text: 'Edit',
    actionId: 'editSelected',
    icon: 'fa-pencil-alt',
    tooltipSettings: {
      text: 'Click in order to edit the single Business which is selected below',
      placement: 'right',
      ariaLabel: 'Click in order to edit the single Business which is selected below'
    },
    isDisabled: true,
  };

  public wrapperSettings: LcDataWrapperSettings = {
    id: 'businessNameWrapper',
    title: 'Business',
    headerButtons: [this.mergeButton, this.editButton],
    dataFields: [
      { label: 'Name', name: 'businessName', sortable: true, filterable: true, exportable: true },
      { label: 'Manufacturer', name: 'isManufacturer', sortable: true, filterable: true, exportable: true },
      { label: 'Verified', name: 'isVerified', sortable: true, filterable: true, exportable: true },
      { label: 'Active', name: 'isActive', sortable: true, filterable: true, exportable: true },
      { label: 'Item Records', name: 'itemRecordReferenceCount', sortable: true, filterable: true, exportable: true }
    ],
    sortSettings: {
      sortFields: [
        { name: 'businessName', label: 'Name' },
        { name: 'isManufacturer', label: 'Manufacturer' },
        { name: 'isVerified', label: 'Verified' },
        { name: 'isActive', label: 'Active' },
        { name: 'itemRecordReferenceCount', label: 'Item Records' }
      ],
      sortDirection: '',
      defaultSortField: 'businessName'
    },
    exportSettings: {
      generateHeaders: true,
      fileName: 'businesses',
      columns: [
        { fieldName: 'businessName', header: 'Name' },
        { fieldName: 'isManufacturer', header: 'Manufacturer', dataType: 'boolean', booleanFalse: 'No', booleanTrue: 'Yes' },
        { fieldName: 'isVerified', header: 'Verified', dataType: 'boolean', booleanFalse: 'No', booleanTrue: 'Yes' },
        { fieldName: 'isActive', header: 'Active', dataType: 'boolean', booleanFalse: 'No', booleanTrue: 'Yes' },
        { fieldName: 'itemRecordReferenceCount', header: 'Item Records' }
      ]
    },
    paginationSettings: {
      itemsPerPage: 25
    },
    showRefresh: true
  };

  constructor(
    private notificationService: NotificationService,
    private catalogLookupService: CatalogLookupService,
    private businessApiService: BusinessApiService,
    private utilService: UtilService,
    protected permissionService: PermissionService, private logger: LoggerService
  ) {}

  public ngOnInit() {
    if (this.permissionService.checkElements(this.editBusinessName)) {
      this.showDetailPanel = false;
    }
  }

  public ngAfterViewInit() {
    setTimeout(() => {
      if (this.businessDetailComponent) {
        this.businessDetailComponent.setVisibility(false);
      }
    });
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public onRefreshClick() {
    this.hidePanels();
    this.search(this.searchText);
  }

  private populateDataWrapper() {
    this.businessNameWrapperComponent.populateDataList(this.businesses);
  }

  public dataDisplayUpdated(data: Business[]) {
    this.businesses = data.length ? data : [];
  }

  public addNewBusinessName() {
    this.hidePanels();
    this.selectedBusiness = new Business();
    this.selectedBusiness.isVerified = false;
    this.selectedBusiness.isManufacturer = true;
    this.selectedBusiness.isActive = true;
    this.displayDetailPanel(true);
  }

  public search(searchText: string) {
    this.isLoading = true;
    this.searchText = searchText;
    this.showDetailPanel  || this.showMergePanel ? this.hidePanels() : '';
    this.resetSelected();
    this.disableButtonHandler(true, this.editButton.actionId);
    this.disableButtonHandler(true, this.mergeButton.actionId);

    const subscription = this.businessApiService.getBusinessSearchResults(searchText)
      .pipe(takeUntil(this.destroy$),
        finalize(() => this.isLoading = false))
      .subscribe((result) => {
        this.businesses = result.results;
        this.totalRecordCount = result.total;
        this.maxRecordCount = result.limit;

        if (result.total > result.limit) {
          this.maxRecordInfoMessage = `${result.total} items found. Only ${result.limit} items have been returned. Please refine your search.`;
          this.maxResultsMessageBox.showDialog();
        }
        this.populateDataWrapper();
      }, (error) => {this.unclickCheckboxes(); console.error(error)});
    subscription.add(() => this.isLoading = false);

    this.populateDataWrapper();
    this.isLoading = false;
  }

  public showMaxRecordInfoMessage(): boolean {
    return this.totalRecordCount > this.maxRecordCount;
  }

  public searchAll() {
    this.isLoading = true;
    this.showDetailPanel || this.showMergePanel ? this.hidePanels() : '';
    this.resetSelected();
    this.disableButtonHandler(true, this.editButton.actionId);
    this.disableButtonHandler(true, this.mergeButton.actionId);

    const subscription = this.businessApiService.getAllBusinesses()
      .pipe(takeUntil(this.destroy$),
        finalize(() => this.isLoading = false))
      .subscribe((result) => {
        this.businesses = result;
        this.populateDataWrapper();
      }, (error) => {this.unclickCheckboxes(); console.error(error)});
    subscription.add(() => this.isLoading = false);

    this.populateDataWrapper();
    this.isLoading = false;
  }

  public needsReview() {
    this.isLoading = true;
    this.showDetailPanel || this.showMergePanel ? this.hidePanels() : '';

    this.disableButtonHandler(true, this.editButton.actionId);
    this.disableButtonHandler(true, this.mergeButton.actionId);

    const subscription = this.businessApiService.getBusinessesNeedingReview()
      .pipe(takeUntil(this.destroy$),
        finalize(() => this.isLoading = false))
      .subscribe((result) => {
        this.businesses = result;
        this.populateDataWrapper();
      }, (error) => {this.unclickCheckboxes(); console.error(error)});
    subscription.add(() => this.isLoading = false);

    this.populateDataWrapper();
    this.isLoading = false;
  }

  public onMergeButtonClick() {
    // backend call to get full Business objects (with associated names)
    this.mergeBusinessIds = [];
    this.selectedRows.map((business: Business) => {
      this.mergeBusinessIds.push(business.id);
    })
    this.getMultiBusinessRecords(this.mergeBusinessIds);
  }

  public onEditButtonClick() {
    if (this.utilService.isNullOrUndefined(this.selectedBusiness.id)){
      this.selectedBusiness = this.selectedRows[0];
    }
    this.showDetails(this.selectedBusiness)
  }

  public showDetails(business: Business) {
    // const business = this.selectedBusiness;
    this.getBusinessRecord(business);
    if (this.permissionService.checkElements(this.editBusinessName)) {
      this.displayDetailPanel(false);
    }
  }

  private displayDetailPanel(isNewBusinessName: boolean) {
    if (this.businessDetailComponent) {
      this.businessDetailComponent.setType(isNewBusinessName);
      this.businessDetailComponent.setVisibility(true);
    }
    this.showDetailPanel = true;
  }

  public hidePanels() {
    this.showDetailPanel = false;
    this.showMergePanel = false;
    if (this.businessDetailComponent) {
      this.businessDetailComponent.setVisibility(false);
      this.selectedRows.length === 1 ? '' : this.selectedBusiness = null;
    }
    if (this.businessMergeComponent) {
      this.businessMergeComponent.setVisibility(false);
      this.mergeBusinessIds = [];
      this.mergeBusinesses = [];
    }
  }

  public submit(businessName: Business) {
    this.upsertBusinessName(businessName);
  }

  public merge(mergeBusinessInfo: MergeBusinessInfo) {
    this.postMergedBusiness(mergeBusinessInfo)
  }



  private postMergedBusiness(mergeBusinessInfo: MergeBusinessInfo) {
    this.isLoading = true;
    const subscription = this.businessApiService.mergeBusinesses(mergeBusinessInfo)
      .pipe(takeUntil(this.destroy$),
        finalize(() => this.isLoading = false))
      .subscribe((result) => {
        if(result) {
          this.handleMergedBusiness(mergeBusinessInfo);
        }
      }, error => {
        this.notificationService.errorMsg('Error attempting to merge Businesses ' + mergeBusinessInfo.primaryBusiness.businessName);
      });
    subscription.add(() => this.isLoading = false);
  }

  private upsertBusinessName(businessName: Business) {
    this.isLoading = true;
    const subscription = this.businessApiService.saveBusiness(JSON.parse(JSON.stringify(this.selectedBusiness)))
      .pipe(takeUntil(this.destroy$),
        finalize(() => this.isLoading = false))
      .subscribe((result) => {
        if (businessName.id) {
          this.handleUpdatedBusinessName(businessName);
        } else {
          this.handleNewBusinessName(businessName);
        }
        this.businesses = [];
        this.resetSelected();
        this.populateDataWrapper();

      }, error => {
        this.notificationService.errorMsg('Error attempting to save Business ' + businessName.businessName);
      });
    subscription.add(() => this.isLoading = false);

    this.populateDataWrapper();
  }

  private handleUpdatedBusinessName(business: Business) {
    this.notificationService.successMsg("Business " + business.businessName + " updated successfully.")
    this.search(business.businessName)
   // this.populateDataWrapper();
    const itemCode = this.businesses.filter(f =>
      f.prefix === business.prefix
      && f.businessName === business.businessName
      && f.isVerified === business.isVerified)[0] as Business;
    if (itemCode) {
      this.showDetails(itemCode);
    }
    this.hidePanels();
  }

  private handleMergedBusiness(mergeBusinessInfo: MergeBusinessInfo) {
    this.notificationService.successMsg('Businesses successfully merged into Business name: ' + mergeBusinessInfo.primaryBusiness.businessName);
    this.search(mergeBusinessInfo.primaryBusiness.businessName)
    this.hidePanels();
  }

  private handleNewBusinessName(business: Business) {
    this.notificationService.successMsg("Business " + business.businessName + " saved successfully.")
    this.search(business.businessName)
    this.hidePanels();
  }

  public delete(businessName: Business) {
    this.isLoading = true;
    const subscription = this.businessApiService.deleteBusiness(businessName)
      .pipe(takeUntil(this.destroy$),
        finalize(() => this.isLoading = false))
      .subscribe((result) => {

        this.populateDataWrapper();
        this.hidePanels();

        if (result === 0) {
          this.notificationService.successMsg('Collection record was successfully deleted.');
        } else {
          this.notificationService.errorMsg('Error deleting record.');
        }
      });
    subscription.add(() => this.isLoading = false);
  }

  public getBusinessRecord(businessName: Business) {
    this.isLoading = true;
    const subscription = this.businessApiService.getBusinessById(businessName.id)
      .pipe(takeUntil(this.destroy$),
        finalize(() => this.isLoading = false))
      .subscribe((result) => {
        this.selectedBusiness = result;
      });
    subscription.add(() => this.isLoading = false);
  }

  public getMultiBusinessRecords (BusinessIds:string []) {
    this.isLoading = true;
    const subscription = this.businessApiService.getBusinessesById(BusinessIds)
      .pipe(takeUntil(this.destroy$),
        finalize(() => this.isLoading = false))
      .subscribe((result) => {
        this.mergeBusinesses = result;
        this.mergeBusinesses.forEach(business => {
          this.selectedRows.forEach(selected => {
            if (selected.id === business.id){
              business.itemRecordReferenceCount = selected.itemRecordReferenceCount !== null ? selected.itemRecordReferenceCount : 0;
            }
          })
          }
        )
        this.showMergePanel = true;
      });
    subscription.add(() => this.isLoading = false);
  }

  public onCheckboxClicked(record: any): void {
    // capture selected row and check number of items selcted
    const index = this.selectedRows.indexOf(record);

    if (record.selected === true) {
      this.selectedRows.push(record);
    } else {
      this.selectedRows.splice(index, 1);
    }

    if (this.selectedRows.length === 1) {
      this.selectedBusiness = this.selectedRows[0];
      this.disableButtonHandler(false, this.editButton.actionId);
      this.disableButtonHandler(true, this.mergeButton.actionId);
    } else if (this.selectedRows.length >= 2) {
      if (this.showDetailPanel || this.showMergePanel) {
        this.hidePanels();
      }
      this.disableButtonHandler(true, this.editButton.actionId);
      this.disableButtonHandler(false, this.mergeButton.actionId);
    } else {
      if (this.showDetailPanel || this.showMergePanel) {
        this.hidePanels();
      }
      this.disableButtonHandler(true, this.editButton.actionId);
      this.disableButtonHandler(true, this.mergeButton.actionId);
    }
  }

  public headerButtonClicked(actionId: string): void {
    this.hidePanels();
    switch (actionId) {
      case 'mergeSelected':
        this.onMergeButtonClick();
        break;
      case 'editSelected':
        this.onEditButtonClick();
        break;
      default:
        this.logger.error(`No action defined for '${actionId}'`);
    }
  }

  public resetSelected(): void {
    this.mergeBusinessIds = [];
    this.selectedRows = [];
    this.selectedBusiness = null;
  }

  public disableButtonHandler(isDisabled: boolean, buttonActionId: string): void {
    switch (buttonActionId) {
      case "mergeSelected":
        isDisabled ? this.mergeButton.isDisabled = true : this.mergeButton.isDisabled = false;
        break;
      case "editSelected":
        isDisabled ? this.editButton.isDisabled = true : this.editButton.isDisabled = false;
        break;
    }
  }

  private unclickCheckboxes() {
    for (let i in this.selectedRows) {
      const index = this.businesses.findIndex(arr => arr.id === this.selectedRows[i].id);
      this.businesses[index].selected = false;
    }
    this.resetSelected();
  }

}

