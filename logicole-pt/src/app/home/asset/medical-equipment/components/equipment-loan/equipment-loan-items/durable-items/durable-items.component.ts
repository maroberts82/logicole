import {Component, EventEmitter, OnDestroy, OnInit, Output, ViewChild} from '@angular/core';
import {MedicalEquipmentService} from '../../../../services/medical-equipment.service';
import {UtilService} from '../../../../../../../services/util.service';
import {LoginService, NotificationService} from '@lc-services/*';
import {
  ButtonTypeEnum,
  LcDataWrapperComponent,
  LcDataWrapperSettings,
  LcHeaderButton,
  LcMessageBox2Component
} from '@lc-common-components';
import {finalize, takeUntil} from 'rxjs/operators';
import {Subject} from 'rxjs';
import {SearchCriterion} from '../../../../../../../models/search-criterion.model';
import {Asset} from '../../../../../asset-management/models/asset.model';
import {NgForm} from '@angular/forms';
import {MedicalEquipmentAssetLoan} from '../../../../models/medical-equipment-asset-loan.model';
import {MessageBoxConfiguration} from '@lc-app-models';
import {MedicalEquipmentAssetLoanRef} from '../../../../models/medical-equipment-asset-loan-ref.model';
import {CatalogRef} from 'app/home/catalog/models/catalog-ref.model';
import {DurableItemsOnLoan} from '../../../../models/durable-items-on-loan.model';

@Component({
  selector: 'lc-durable-items',
  templateUrl: './durable-items.component.html'
})
export class DurableItemsComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();
  private maxRecordCount: number = 500;
  private totalRecordCount: number;

  public aggregations = [];
  public durableItemsPagingSelections: Array<number> = [25, 50, 100, 200, 500];

  public durableItemsOptions: string[] = [];
  public searchCriteria: SearchCriterion[] = [];

  public loanByName: string = '';
  public maxRecordInfoMessage: string = '';
  public searchInput: string = '';

  public collapsed: boolean = false;
  public isAllSelected: boolean;
  public isDurableItemNew: boolean = false;
  public isLoadingDurableItems: boolean = false;
  public isMultiSelectEnabled: boolean = false;
  public isMultiSelectAvailableToLoanEnabled: boolean = false;
  public isSearchLoading: boolean = false;
  public loadingDurableItems: boolean = false;
  public searchButtonClicked: boolean = false;

  @ViewChild('editDurableItemsForm', { static: false }) public editDurableItemsForm: NgForm;

  @Output() public renewDurableItems: EventEmitter<MedicalEquipmentAssetLoan> = new EventEmitter();

  @ViewChild('renewDurableItemsForm', {static: false}) public renewDurableItemsForm: NgForm;

  @ViewChild('renewDurableItemsMessageBox', {static: true})
  public renewDurableItemsMessageBox: LcMessageBox2Component;
  public renewDurableItemsMessageBoxConfig: MessageBoxConfiguration = {
    showButtons: 'showOkCancelButtons',
    modalSize: 'small',
    parentCloseModal: true,
    allowBackdropClickToClose: false,
    allowEscapeToClose: false
  };

  @ViewChild('durableItemsWrapper', {static: false})
  public durableItemsWrapperComponent: LcDataWrapperComponent;
  public durableItemsWrapperSettings: LcDataWrapperSettings = {
    id: 'durableItemsWrapper',
    title: 'Durable Items',
    showRefresh: true,
    paginationSettings: {itemsPerPage: 10},
    headerButtons: [],
    dataFields: [
      {name: 'identifier', label: 'Item Id', sortable: true, filterable: true, exportable: true},
      {name: 'assetRef.nomenclatureRef.nomenclatureText', label: 'Nomenclature', sortable: true, filterable: true, exportable: true},
      {name: 'lastInspectionDate', label: 'Last Inspection Date', sortable: true, filterable: true, exportable: true},
      {name: 'loanByName', label: 'Loaned by Name', sortable: true, filterable: true, exportable: true},
      {name: 'loanStartDate', label: 'Loan Start Date', sortable: true, filterable: true, exportable: true},
      {name: 'loanEndDate', label: 'Loan End Date', sortable: true, filterable: true, exportable: true},
      {name: 'isRenewed', label: 'Renewal', sortable: true, filterable: true, exportable: true}
    ],
    sortSettings: {
      sortFields: [
        {name: 'identifier', label: 'Item id'},
        {name: 'assetRef.nomenclatureRef.nomenclatureText', label: 'Nomenclature'},
        {name: 'lastInspectionDate', label: 'Last Inspection Date'},
        {name: 'loanByName', label: 'Loaned by Name'},
        {name: 'loanStartDate', label: 'Loan Start Date'},
        {name: 'loanEndDate', label: 'Loan End Date'},
        {name: 'isRenewed', label: 'Renewal'},
      ],
      sortDirection: '-',
      defaultSortField: 'identifier'
    },
    isInnerObject: true
  };

  private addDurableItemsHeaderButton: LcHeaderButton = {
    text: 'Add',
    actionId: 'addDurableItems',
    icon: 'fas fa-plus',
    tooltipSettings: {
      text: 'Add Durable Item(s) to the Loan',
      placement: 'right',
      ariaLabel: 'Add Durable Item(s) to the Loan'
    }
  };

  private cancelMultiSelectHeaderButton: LcHeaderButton = {
    actionId: 'cancelMultiSelect',
    text: 'Cancel',
    icon: 'fas fa-times'
  };

  private multiSelectHeaderButton: LcHeaderButton = {
    actionId: 'multiSelect',
    text: '',
    icon: 'fas fa-tasks',
    tooltipSettings: {
      text: 'Show/Hide Multi-Select',
      placement: 'right',
      ariaLabel: 'Show or Hide Multi-Select'
    }
  };

  private renewDurableItemsHeaderButton: LcHeaderButton = {
    text: 'Renew',
    actionId: 'renewDurableItems',
    icon: 'fas fa-calendar-alt',
    tooltipSettings: {
      text: 'Renew Durable Item(s) on the Loan',
      placement: 'right',
      ariaLabel: 'Renew Durable Item(s) on the Loan'
    }
  };

  private renewSelectedDurableItemsHeaderButton: LcHeaderButton = {
    text: 'Renew Selected',
    actionId: 'renewSelectedDurableItems',
    icon: 'fas fa-calendar-alt',
    tooltipSettings: {
      text: 'Renew Selected Durable Item(s) on the Loan',
      placement: 'right',
      ariaLabel: 'Renew Selected Durable Item(s) on the Loan'
    }
  };

  private returnDurableItemsHeaderButton: LcHeaderButton = {
    text: 'Return',
    actionId: 'returnDurableItems',
    icon: 'fas fa-trash',
    tooltipSettings: {
      text: 'Return Durable Item(s) from the Loan',
      placement: 'right',
      ariaLabel: 'Return Durable Item(s) from the Loan'
    }
  };

  private returnSelectedDurableItemsHeaderButton: LcHeaderButton = {
    text: 'Return Selected',
    actionId: 'returnSelectedDurableItems',
    icon: 'fas fa-trash',
    tooltipSettings: {
      text: 'Return selected Durable Item(s) from the Loan',
      placement: 'right',
      ariaLabel: 'Return selected Durable Item(s) from the Loan'
    }
  };

  constructor(public loginService: LoginService,
              public medicalEquipmentService: MedicalEquipmentService,
              public utilService: UtilService,
              private notificationService: NotificationService) {
  }

  public ngOnInit() {
    this.loadDurableItemsOnLoan();
    this.subscribeToRefresh();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public onCancelAddDurableItems() {
    this.medicalEquipmentService.isDurableItemAdding = false;
    this.medicalEquipmentService.durableItemsListEdit = [];
    this.initializeHeaderButtons();
  }

  public clearSearchInput(): void {
    this.searchInput = '';
    this.totalRecordCount = 0;
    this.searchButtonClicked = false;
  }

  public onClickNewDurableItem() {
    const newDurableItem: DurableItemsOnLoan = new DurableItemsOnLoan();

    delete newDurableItem.isMarkedForDelete;
    this.isDurableItemNew = true;
    this.medicalEquipmentService.isDurableItemAdding = true;
    this.medicalEquipmentService.editingAnyComponent = true;
    newDurableItem.isRenewed = false;
    newDurableItem.quantity = 0;
    newDurableItem.catalogItemSourcingRef = new CatalogRef();
    newDurableItem.equipmentLoanRef = new MedicalEquipmentAssetLoanRef();
    this.medicalEquipmentService.durableItemsListEdit.push(newDurableItem);
  }

  public dataDisplayUpdated(data: any): void {
    this.medicalEquipmentService.allMESearchResults = data.length ? data : [];
  }

  public durableItemsDataUpdated(records: Array<DurableItemsOnLoan>): void {
    this.medicalEquipmentService.durableItemsOnLoan = records.length ? records : [];
  }

  public loadDurableItemsOnLoan() {
    this.loadingDurableItems = true;
    const itemCount: number = 0;

    if (itemCount > 0) {
      this.populateDataList(this.medicalEquipmentService.durableItemsOnLoan);
      this.initializeHeaderButtons();
    } else {
      this.medicalEquipmentService.durableItemsOnLoan = [];
      this.loadingDurableItems = false;
      this.removeAllHeaderButtons();
      this.addHeaderButton(this.addDurableItemsHeaderButton);
    }
  }

// TODO: Use this method when Catalog provides an EP.
  /*public loadDurableItemsOnLoan() {
    this.loadingDurableItems = true;
    let itemCount: number = 0;

    this.medicalEquipmentService.getDurableItemsByLoanId(this.medicalEquipmentService.selectedMELoan.id)
      .pipe(takeUntil(this.destroy$), finalize(() => this.loadingDurableItems = false))
      .subscribe(items => {
        this.medicalEquipmentService.durableItemsOnLoan = [];
        this.medicalEquipmentService.durableItemsOnLoan = items;
        itemCount = items.length;
        this.loadingDurableItems = false;

        if (itemCount > 0) {
          this.populateDataList(this.medicalEquipmentService.durableItemsOnLoan);
          this.initializeHeaderButtons();
        } else {
          this.removeAllHeaderButtons();
          this.addHeaderButton(this.addDurableItemsHeaderButton);
        }
      });
  }*/

  public loadDurableItemsAvailableToLoan(): number {
    this.loadingDurableItems = true;
    this.searchButtonClicked = true;
    let itemCount: number = 0;

    this.medicalEquipmentService.getDurableItemsAvailableToLoan()
      .pipe(takeUntil(this.destroy$), finalize(() => this.loadingDurableItems = false))
      .subscribe(items => {
        this.medicalEquipmentService.durableItemsAvailableToLoan = [];
        this.medicalEquipmentService.durableItemsAvailableToLoan = items;

        this.durableItemsOptions = [];
        items.forEach(item => {
          this.durableItemsOptions.push(item.catalogItemIdentifier);
        });

        itemCount = items.length;
        this.loadingDurableItems = false;
      });

    return itemCount;
  }

  public onItemIdChange(itemId: string, i) {
    const name = this.loginService.getCurrentUser().profile.firstName + ' ' + this.loginService.getCurrentUser().profile.lastName;
    if (itemId) {
      this.medicalEquipmentService.durableItemsAvailableToLoan.forEach(durableItem => {
        if (durableItem.catalogItemIdentifier === itemId) {
          this.medicalEquipmentService.durableItemsListEdit[i].isRenewed = false;
          this.medicalEquipmentService.durableItemsListEdit[i].catalogItemSourcingRef.price = durableItem.price;
          this.medicalEquipmentService.durableItemsListEdit[i].loanByName = name;
          this.medicalEquipmentService.durableItemsListEdit[i].catalogItemSourcingRef.id = durableItem.id;
        }
      });
    }
  }

  public onHeaderButtonClick(actionId: string): void {
    if (actionId === 'addDurableItems') {
      this.onAddDurableItemsToLoan();
    } else if (actionId === 'cancelMultiSelect') {
      this.onCancelMultiSelect();
    } else if (actionId === 'multiSelect') {
      this.onMultiSelect();
    } else if (actionId === 'returnDurableItems') {
      this.onReturnDurableItemsFromLoan();
    } else if (actionId === 'returnSelectedDurableItems') {
      this.onReturnSelectedDurableItemsFromLoan();
    } else if (actionId === 'renewDurableItems') {
      this.onRenewDurableItems();
    } else if (actionId === 'renewSelectedDurableItems') {
      this.onRenewSelectedDurableItems();
    }
  }

  public onRemoveDurableItem(index: number) {
    if (!this.utilService.isNullOrEmpty(this.medicalEquipmentService.durableItemsListEdit[index])) {
      this.medicalEquipmentService.durableItemsListEdit.splice(index, 1);
    }
  }

  public onSaveDurableItemsToLoan() {
    this.deleteDurableItems();

    if (this.medicalEquipmentService.durableItemsListEdit.length === 0) {
      this.notificationService.infoMsg('Please add one or more Durable Items');
    } else {
      if (this.isValid()) {
        this.medicalEquipmentService.addDurableItemsToLoan(this.medicalEquipmentService.selectedMELoan.id, this.medicalEquipmentService.durableItemsListEdit)
          .pipe(takeUntil(this.destroy$))
          .subscribe(loan => {
            this.medicalEquipmentService.selectedMELoan = loan;
            this.medicalEquipmentService.isDurableItemAdding = false;
            this.isMultiSelectAvailableToLoanEnabled = false;
            this.loadDurableItemsOnLoan();
            this.notificationService.successMsg('Durable items added to loan');
            this.removeAllHeaderButtons();
            this.addHeaderButton(this.addDurableItemsHeaderButton);
            this.addHeaderButton(this.renewSelectedDurableItemsHeaderButton);
            this.addHeaderButton(this.returnDurableItemsHeaderButton);
          });
      }
    }
  }

  public onSelectAllSwitchClick(): void {
    this.medicalEquipmentService.durableItemsOnLoan.forEach(equipmentItem => equipmentItem['selected'] = this.isAllSelected);
  }

  public renewDurableItemsOnLoan(buttonType: ButtonTypeEnum) {
    if (ButtonTypeEnum.OK === buttonType) {
      if (this.renewDurableItemsForm.valid && this.medicalEquipmentService.additionalRenewalDaysDurable > 0) {
        this.medicalEquipmentService.renewDurableItemsOnLoan()
          .pipe()
          .subscribe(loan => {
            this.renewDurableItems.emit(loan);
            this.medicalEquipmentService.selectedMELoan = loan;
            this.medicalEquipmentService.additionalRenewalDaysDurable = 0;
            this.medicalEquipmentService.isDurableItemAdding = false;
            this.isMultiSelectEnabled = false;

            this.loadDurableItemsOnLoan();

            this.removeAllHeaderButtons();
            this.addHeaderButton(this.addDurableItemsHeaderButton);

            if (this.medicalEquipmentService.durableItemsOnLoan.length > 0) {
              this.addHeaderButton(this.renewDurableItemsHeaderButton);
              this.addHeaderButton(this.returnDurableItemsHeaderButton);
            }
          });
      } else {
        this.notificationService.errorMsg('Please enter additional renewal days');
      }

      this.messageBoxClose();
    } else if (ButtonTypeEnum.Cancel === buttonType) {
      this.renewDurableItemsForm.resetForm();
      this.messageBoxClose();

    }
  }

  public showMaxRecordInfoMessage(): boolean {
    return this.totalRecordCount > this.maxRecordCount;
  }

  public trackByRecordId(index: number, record: Asset) {
    return record.id;
  }

  private addHeaderButton(lcHeaderButton: LcHeaderButton): void {
    this.durableItemsWrapperSettings.headerButtons.push(lcHeaderButton);
  }

  private deleteDurableItems() {
    this.medicalEquipmentService.durableItemsListEdit
      .filter(equipmentItem => (equipmentItem.isMarkedForDelete || !equipmentItem.loanStartDate))
      .forEach(item => this.medicalEquipmentService.durableItemsListEdit.pop());

    for (let i = 0; i < this.medicalEquipmentService.durableItemsListEdit.length; i++) {
      delete this.medicalEquipmentService.durableItemsListEdit[i].isMarkedForDelete;
    }
  }

  private initializeHeaderButtons() {
    this.removeAllHeaderButtons();
    this.addHeaderButton(this.addDurableItemsHeaderButton);

    if (!this.medicalEquipmentService.isMedicalEquipmentLoanNew && this.medicalEquipmentService.durableItemsOnLoan.length > 0 ) {
      this.addHeaderButton(this.renewDurableItemsHeaderButton);
      this.addHeaderButton(this.returnDurableItemsHeaderButton);
    }
  }

  private isValid(): boolean {
    let isValid: boolean = true;
    let isValidDates: boolean = true;

    if (!this.editDurableItemsForm.valid) {
      isValid = false;
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.editDurableItemsForm));
    } else {
      this.medicalEquipmentService.durableItemsListEdit.forEach(item => {
        if (item.loanStartDate >= item.loanEndDate && isValidDates) {
          this.notificationService.errorMsg('Loan End Date must be after Loan Start Date');
          isValidDates = false;
          isValid = false;
        }
      });
    }

    return isValid;
  }

  private messageBoxClose() {
    this.renewDurableItemsMessageBox.hideDialog();
  }

  private messageBoxOpen() {
    this.renewDurableItemsMessageBox.showDialog();
  }

  private onAddDurableItemsToLoan() {
    this.isMultiSelectAvailableToLoanEnabled = true;
    this.medicalEquipmentService.isDurableItemAdding = true;
    this.medicalEquipmentService.durableItemsListEdit = [];
    this.onClickNewDurableItem();
    this.loadDurableItemsAvailableToLoan();
  }

  private onCancelMultiSelect(): void {
    this.isMultiSelectEnabled = false;
    this.unSelectAll();
    this.initializeHeaderButtons();
  }

  private onMultiSelect(): void {
    this.isMultiSelectEnabled = false;
    this.removeAllHeaderButtons();
    this.addHeaderButton(this.addDurableItemsHeaderButton);
    this.addHeaderButton(this.cancelMultiSelectHeaderButton);
  }

  private openRenewDurableItemsMessageBox() {
    this.messageBoxOpen();
  }

  private populateDataList(results) {
    return this.durableItemsWrapperComponent ? this.durableItemsWrapperComponent.populateDataList(results) : '';
  }

  private onRenewDurableItems() {
    this.isMultiSelectEnabled = true;
    this.removeAllHeaderButtons();
    this.addHeaderButton(this.renewSelectedDurableItemsHeaderButton);
    this.addHeaderButton(this.cancelMultiSelectHeaderButton);
  }

  private onRenewSelectedDurableItems() {
    const durableItemsIdsToRenewList: Array<string> = this.medicalEquipmentService.getSelectedDurableItemIdsToRenew();
    if (durableItemsIdsToRenewList.length === 0) {
      this.notificationService.infoMsg('Please select one or more Durable Items for renewal');
    } else {
      this.openRenewDurableItemsMessageBox();
    }
  }

  private onReturnDurableItemsFromLoan() {
    this.isMultiSelectEnabled = true;
    this.removeAllHeaderButtons();
    this.addHeaderButton(this.returnSelectedDurableItemsHeaderButton);
    this.addHeaderButton(this.cancelMultiSelectHeaderButton);
  }

  private onReturnSelectedDurableItemsFromLoan() {
    const durableItemsToReturnList: Array<DurableItemsOnLoan> = this.medicalEquipmentService.getSelectedDurableItemsToReturn();

    if (durableItemsToReturnList.length === 0) {
      this.notificationService.infoMsg('Please select one or more Durable Items for return');
    } else {
      this.medicalEquipmentService.returnDurableItemsFromLoan(this.medicalEquipmentService.selectedMELoan.id, durableItemsToReturnList)
        .pipe(takeUntil(this.destroy$))
        .subscribe(loan => {
          this.medicalEquipmentService.isDurableItemAdding = false;
          this.isMultiSelectEnabled = false;
          this.medicalEquipmentService.selectedMELoan = loan;
          this.notificationService.successMsg('Durable item(s) returned from loan');

          this.loadDurableItemsOnLoan();

          this.removeAllHeaderButtons();
          this.addHeaderButton(this.addDurableItemsHeaderButton);

          if (this.medicalEquipmentService.durableItemsOnLoan.length > 0) {
            this.addHeaderButton(this.renewDurableItemsHeaderButton);
            this.addHeaderButton(this.returnDurableItemsHeaderButton);
          }
        });
    }
  }

  private removeAllHeaderButtons() {
    this.removeHeaderButton(this.addDurableItemsHeaderButton);
    this.removeHeaderButton(this.cancelMultiSelectHeaderButton);
    this.removeHeaderButton(this.multiSelectHeaderButton);
    this.removeHeaderButton(this.renewDurableItemsHeaderButton);
    this.removeHeaderButton(this.renewSelectedDurableItemsHeaderButton);
    this.removeHeaderButton(this.returnDurableItemsHeaderButton);
    this.removeHeaderButton(this.returnSelectedDurableItemsHeaderButton);
  }

  private removeHeaderButton(lcHeaderButton: LcHeaderButton): void {
    const headerButtons = this.durableItemsWrapperSettings.headerButtons;
    const index: number = headerButtons.indexOf(lcHeaderButton);
    if (index !== -1) {
      headerButtons.splice(index, 1);
    }
  }

  private subscribeToRefresh() {
    this.utilService.subscribeToRefresh(this.destroy$,
      this.medicalEquipmentService.refreshDurableItemsOnLoanList$,
      this.loadDurableItemsOnLoan.bind(this));
  }

  private unSelectAll(): void {
    this.isAllSelected = false;
    this.medicalEquipmentService.durableItemsOnLoan.forEach(equipmentItem => equipmentItem['selected'] = false);
  }
}
