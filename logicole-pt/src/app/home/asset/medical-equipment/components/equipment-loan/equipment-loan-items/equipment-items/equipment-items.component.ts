import {Component, EventEmitter, OnDestroy, OnInit, Output, ViewChild} from '@angular/core';
import {MedicalEquipmentService} from '../../../../services/medical-equipment.service';
import {UtilService} from '../../../../../../../services/util.service';
import {LoginService, NotificationService} from '@lc-services/*';
import {Subject} from 'rxjs';
import {SearchCriterion} from '../../../../../../../models/search-criterion.model';
import {
  ButtonTypeEnum,
  LcDataWrapperComponent,
  LcDataWrapperSettings,
  LcHeaderButton,
  LcMessageBox2Component
} from '@lc-common-components';
import {finalize, takeUntil} from 'rxjs/operators';
import {Asset} from '../../../../../asset-management/models/asset.model';
import {MedicalEquipmentItemsOnLoan} from '../../../../models/medical-equipment-items-on-loan.model';
import {MedicalEquipmentAssetLoanRef} from '../../../../models/medical-equipment-asset-loan-ref.model';
import {AssetRef} from '../../../../../asset-management/models/asset-ref.model';
import {NgForm} from '@angular/forms';
import {MedicalEquipmentAssetLoan} from '../../../../models/medical-equipment-asset-loan.model';
import {MessageBoxConfiguration} from '@lc-app-models';

@Component({
  selector: 'lc-equipment-items',
  templateUrl: './equipment-items.component.html'
})
export class EquipmentItemsComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();
  private maxRecordCount: number = 500;
  private totalRecordCount: number;

  public aggregations = [];
  public equipmentItemsPagingSelections: Array<number> = [25, 50, 100, 200, 500];

  public ecnOptions: string[] = [];
  public searchCriteria: SearchCriterion[] = [];

  public loanByName: string = '';
  public maxRecordInfoMessage: string = '';
  public searchInput: string = '';

  public collapsed: boolean = false;
  public isAllSelected: boolean;
  public isEquipmentItemNew: boolean = false;
  public isLoadingECNs: boolean = false;
  public isMultiSelectEnabled: boolean = false;
  public isMultiSelectNoLoanEnabled: boolean = false;
  public isSearchLoading: boolean = false;
  public loadingEquipmentItems: boolean = false;
  public searchButtonClicked: boolean = false;

  @ViewChild('editEquipmentItemsForm', { static: false }) public editEquipmentItemsForm: NgForm;

  @Output() public renewEquipmentItems: EventEmitter<MedicalEquipmentAssetLoan> = new EventEmitter();

  @ViewChild('renewEquipmentItemsForm', {static: false}) public renewEquipmentItemsForm: NgForm;

  @ViewChild('renewEquipmentItemsMessageBox', {static: true})
  public renewEquipmentItemsMessageBox: LcMessageBox2Component;
  public renewEquipmentItemsMessageBoxConfig: MessageBoxConfiguration = {
    showButtons: 'showOkCancelButtons',
    modalSize: 'small',
    parentCloseModal: true,
    allowBackdropClickToClose: false,
    allowEscapeToClose: false
  };

  @ViewChild('equipmentItemsWrapper', {static: false})
  public equipmentItemsWrapperComponent: LcDataWrapperComponent;
  public equipmentItemsWrapperSettings: LcDataWrapperSettings = {
    id: 'equipmentItemsWrapper',
    title: 'Equipment Items',
    showRefresh: true,
    paginationSettings: {itemsPerPage: 10},
    headerButtons: [],
    dataFields: [
      {name: 'identifier', label: 'Equipment Control Number', sortable: true, filterable: true, exportable: true},
      {name: 'assetRef.nomenclatureRef.nomenclatureText', label: 'Nomenclature', sortable: true, filterable: true, exportable: true},
      {name: 'lastInspectionDate', label: 'Last Inspection Date', sortable: true, filterable: true, exportable: true},
      {name: 'loanByName', label: 'Loaned by Name', sortable: true, filterable: true, exportable: true},
      {name: 'loanStartDate', label: 'Loan Start Date', sortable: true, filterable: true, exportable: true},
      {name: 'loanEndDate', label: 'Loan End Date', sortable: true, filterable: true, exportable: true},
      {name: 'isRenewed', label: 'Renewal', sortable: true, filterable: true, exportable: true}
    ],
    sortSettings: {
      sortFields: [
        {name: 'identifier', label: 'Equipment Control Number'},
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

  private addEquipmentItemsHeaderButton: LcHeaderButton = {
    text: 'Add',
    actionId: 'addEquipmentItems',
    icon: 'fas fa-plus',
    tooltipSettings: {
      text: 'Add Equipment Item(s) to the Loan',
      placement: 'right',
      ariaLabel: 'Add Equipment Item(s) to the Loan'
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

  private renewEquipmentItemsHeaderButton: LcHeaderButton = {
    text: 'Renew',
    actionId: 'renewEquipmentItems',
    icon: 'fas fa-calendar-alt',
    tooltipSettings: {
      text: 'Renew Equipment Item(s) on the Loan',
      placement: 'right',
      ariaLabel: 'Renew Equipment Item(s) on the Loan'
    }
  };

  private renewSelectedEquipmentItemsHeaderButton: LcHeaderButton = {
    text: 'Renew Selected',
    actionId: 'renewSelectedEquipmentItems',
    icon: 'fas fa-calendar-alt',
    tooltipSettings: {
      text: 'Renew Selected Equipment Item(s) on the Loan',
      placement: 'right',
      ariaLabel: 'Renew Selected Equipment Item(s) on the Loan'
    }
  };

  private returnEquipmentItemsHeaderButton: LcHeaderButton = {
    text: 'Return',
    actionId: 'returnEquipmentItems',
    icon: 'fas fa-trash',
    tooltipSettings: {
      text: 'Return Equipment Item(s) from the Loan',
      placement: 'right',
      ariaLabel: 'Return Equipment Item(s) from the Loan'
    }
  };

  private returnSelectedEquipmentItemsHeaderButton: LcHeaderButton = {
    text: 'Return Selected',
    actionId: 'returnSelectedEquipmentItems',
    icon: 'fas fa-trash',
    tooltipSettings: {
      text: 'Return selected Equipment Item(s) from the Loan',
      placement: 'right',
      ariaLabel: 'Return selected Equipment Item(s) from the Loan'
    }
  };

  constructor(public loginService: LoginService,
              public medicalEquipmentService: MedicalEquipmentService,
              public utilService: UtilService,
              private notificationService: NotificationService) {
  }

  public ngOnInit() {
    this.loadEquipmentItems();
    this.subscribeToRefresh();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public onCancelAddEquipmentItems() {
    this.medicalEquipmentService.isEquipmentItemAdding = false;
    this.medicalEquipmentService.equipmentItemsListEdit = [];
    this.initializeHeaderButtons();
  }

  public clearSearchInput(): void {
    this.searchInput = '';
    this.totalRecordCount = 0;
    this.searchButtonClicked = false;
  }

  public onClickNewEquipmentItem() {
    const newEquipmentItem: MedicalEquipmentItemsOnLoan = new MedicalEquipmentItemsOnLoan();

    delete newEquipmentItem.isMarkedForDelete;
    this.isEquipmentItemNew = true;
    this.medicalEquipmentService.isEquipmentItemAdding = true;
    this.medicalEquipmentService.editingAnyComponent = true;
    newEquipmentItem.isRenewed = false;
    newEquipmentItem.identifier = '';
    newEquipmentItem.assetRef = new AssetRef();
    newEquipmentItem.equipmentLoanRef = new MedicalEquipmentAssetLoanRef();
    this.medicalEquipmentService.equipmentItemsListEdit.push(newEquipmentItem);
  }

  public dataDisplayUpdated(data: any): void {
    this.medicalEquipmentService.allMESearchResults = data.length ? data : [];
  }

  public equipmentItemsDataUpdated(records: Array<Asset>): void {
    this.medicalEquipmentService.equipmentItems = records.length ? records : [];
  }

  public loadEquipmentItems() {
    this.loadingEquipmentItems = true;
    let itemCount: number = 0;

    this.medicalEquipmentService.getEquipmentItemsByLoanId(this.medicalEquipmentService.selectedMELoan.id)
      .pipe(takeUntil(this.destroy$), finalize(() => this.loadingEquipmentItems = false))
      .subscribe(items => {
        this.medicalEquipmentService.equipmentItemsOnLoan = [];
        this.medicalEquipmentService.equipmentItemsOnLoan = items;
        itemCount = items.length;
        this.loadingEquipmentItems = false;

        if (itemCount > 0) {
          this.populateDataList(this.medicalEquipmentService.equipmentItemsOnLoan);
          this.initializeHeaderButtons();
        } else {
          this.removeAllHeaderButtons();
          this.addHeaderButton(this.addEquipmentItemsHeaderButton);
        }
      });
  }

  public loadEquipmentItemsNoLoan(): number {
    this.loadingEquipmentItems = true;
    this.searchButtonClicked = true;
    let itemCount: number = 0;

    this.medicalEquipmentService.getEquipmentItemsWithNoLoanId(this.medicalEquipmentService.selectedMELoan.loanFromInformation.loanFromCustomerRef.id)
      .pipe(takeUntil(this.destroy$), finalize(() => this.loadingEquipmentItems = false))
      .subscribe(items => {
        this.medicalEquipmentService.equipmentItemsNoLoan = [];
        this.medicalEquipmentService.equipmentItemsNoLoan = items;

        this.ecnOptions = [];
        items.forEach(item => {
          this.ecnOptions.push(item.identifier);
        });

        itemCount = items.length;
        this.loadingEquipmentItems = false;
      });

    return itemCount;
  }

  public onECNChange(ecn: string, i) {
    const name = this.loginService.getCurrentUser().profile.firstName + ' ' + this.loginService.getCurrentUser().profile.lastName;
    if (ecn) {
      this.medicalEquipmentService.equipmentItemsNoLoan.forEach(equipmentItem => {
        if (equipmentItem.identifier === ecn) {
          this.medicalEquipmentService.equipmentItemsListEdit[i].isRenewed = false;
          // TODO: Where does lastInspectionDate actually live?
          this.medicalEquipmentService.equipmentItemsListEdit[i].lastInspectionDate = equipmentItem.conditionInformation.installDate;
          this.medicalEquipmentService.equipmentItemsListEdit[i].loanByName = name;
          this.medicalEquipmentService.equipmentItemsListEdit[i].assetRef.id = equipmentItem.id;
          this.medicalEquipmentService.equipmentItemsListEdit[i].assetRef.identifier = equipmentItem.identifier;
          this.medicalEquipmentService.equipmentItemsListEdit[i].assetRef.nomenclatureRef = equipmentItem.nomenclatureRef;
        }
      });
    }
  }

  public onHeaderButtonClick(actionId: string): void {
    if (actionId === 'addEquipmentItems') {
      this.onAddEquipmentItemsToLoan();
    } else if (actionId === 'cancelMultiSelect') {
      this.onCancelMultiSelect();
    } else if (actionId === 'multiSelect') {
      this.onMultiSelect();
    } else if (actionId === 'returnEquipmentItems') {
      this.onReturnEquipmentItemsFromLoan();
    } else if (actionId === 'returnSelectedEquipmentItems') {
      this.onReturnSelectedEquipmentItemsFromLoan();
    } else if (actionId === 'renewEquipmentItems') {
      this.onRenewEquipmentItems();
    } else if (actionId === 'renewSelectedEquipmentItems') {
      this.onRenewSelectedEquipmentItems();
    }
  }

  public onRemoveEquipmentItem(index: number) {
    if (!this.utilService.isNullOrEmpty(this.medicalEquipmentService.equipmentItemsListEdit[index])) {
      this.medicalEquipmentService.equipmentItemsListEdit.splice(index, 1);
    }
  }

  public onSaveEquipmentItemsToLoan() {
    const equipmentItemsList: Array<MedicalEquipmentItemsOnLoan> = this.medicalEquipmentService.equipmentItemsListEdit;

    this.deleteEquipmentItems();

    if (equipmentItemsList.length === 0) {
      this.notificationService.infoMsg('Please add one or more Equipment Items');
    } else {
      if (this.isValid()) {
        this.medicalEquipmentService.addEquipmentItemsToLoan(this.medicalEquipmentService.selectedMELoan.id, equipmentItemsList)
          .pipe(takeUntil(this.destroy$))
          .subscribe(loan => {
            this.medicalEquipmentService.selectedMELoan = loan;
            this.medicalEquipmentService.isEquipmentItemAdding = false;
            this.isMultiSelectNoLoanEnabled = false;
            this.loadEquipmentItems();
            this.notificationService.successMsg('Equipment items added to loan');
            this.removeAllHeaderButtons();
            this.addHeaderButton(this.addEquipmentItemsHeaderButton);
            this.addHeaderButton(this.renewSelectedEquipmentItemsHeaderButton);
            this.addHeaderButton(this.returnEquipmentItemsHeaderButton);
          });
      }
    }
  }

  public onSelectAllSwitchClick(): void {
    this.medicalEquipmentService.equipmentItemsOnLoan.forEach(equipmentItem => equipmentItem['selected'] = this.isAllSelected);
  }

  public renewEquipmentItemsOnLoan(buttonType: ButtonTypeEnum) {
    if (ButtonTypeEnum.OK === buttonType) {
      if (this.renewEquipmentItemsForm.valid && this.medicalEquipmentService.additionalRenewalDaysEquipment > 0) {
        this.medicalEquipmentService.renewEquipmentItemsOnLoan()
          .pipe()
          .subscribe(loan => {
            this.renewEquipmentItems.emit(loan);
            this.medicalEquipmentService.selectedMELoan = loan;
            this.medicalEquipmentService.additionalRenewalDaysEquipment = 0;
            this.medicalEquipmentService.isEquipmentItemAdding = false;
            this.isMultiSelectEnabled = false;

            this.loadEquipmentItems();

            this.removeAllHeaderButtons();
            this.addHeaderButton(this.addEquipmentItemsHeaderButton);

            if (this.medicalEquipmentService.equipmentItems.length > 0) {
              this.addHeaderButton(this.renewEquipmentItemsHeaderButton);
              this.addHeaderButton(this.returnEquipmentItemsHeaderButton);
            }
          });
      } else {
        this.notificationService.errorMsg('Please enter additional renewal days');
      }

      this.messageBoxClose();
    } else if (ButtonTypeEnum.Cancel === buttonType) {
      this.renewEquipmentItemsForm.resetForm();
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
    this.equipmentItemsWrapperSettings.headerButtons.push(lcHeaderButton);
  }

  private deleteEquipmentItems() {
    this.medicalEquipmentService.equipmentItemsListEdit
      .filter(equipmentItem => (equipmentItem.isMarkedForDelete || !equipmentItem.loanStartDate))
      .forEach(item => this.medicalEquipmentService.equipmentItemsListEdit.pop());

    for (let i = 0; i < this.medicalEquipmentService.equipmentItemsListEdit.length; i++) {
      delete this.medicalEquipmentService.equipmentItemsListEdit[i].isMarkedForDelete;
    }
  }

  private initializeHeaderButtons() {
    this.removeAllHeaderButtons();
    this.addHeaderButton(this.addEquipmentItemsHeaderButton);

    if (!this.medicalEquipmentService.isMedicalEquipmentLoanNew && this.medicalEquipmentService.equipmentItemsOnLoan.length > 0 ) {
      this.addHeaderButton(this.renewEquipmentItemsHeaderButton);
      this.addHeaderButton(this.returnEquipmentItemsHeaderButton);
    }
  }

  private isValid(): boolean {
    let isValid: boolean = true;
    let isValidDates: boolean = true;

    if (!this.editEquipmentItemsForm.valid) {
      isValid = false;
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.editEquipmentItemsForm));
    } else {
      this.medicalEquipmentService.equipmentItemsListEdit.forEach(item => {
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
    this.renewEquipmentItemsMessageBox.hideDialog();
  }

  private messageBoxOpen() {
    this.renewEquipmentItemsMessageBox.showDialog();
  }

  private onAddEquipmentItemsToLoan() {
    this.isMultiSelectNoLoanEnabled = true;
    this.medicalEquipmentService.isEquipmentItemAdding = true;
    this.medicalEquipmentService.equipmentItemsListEdit = [];
    this.onClickNewEquipmentItem();
    this.loadEquipmentItemsNoLoan();
  }

  private onCancelMultiSelect(): void {
    this.isMultiSelectEnabled = false;
    this.unSelectAll();
    this.initializeHeaderButtons();
  }

  private onMultiSelect(): void {
    this.isMultiSelectEnabled = false;
    this.removeAllHeaderButtons();
    this.addHeaderButton(this.addEquipmentItemsHeaderButton);
    this.addHeaderButton(this.cancelMultiSelectHeaderButton);
  }

  private openRenewEquipmentItemsMessageBox() {
    this.messageBoxOpen();
  }

  private populateDataList(results) {
    return this.equipmentItemsWrapperComponent ? this.equipmentItemsWrapperComponent.populateDataList(results) : '';
  }

  private onRenewEquipmentItems() {
    this.isMultiSelectEnabled = true;
    this.removeAllHeaderButtons();
    this.addHeaderButton(this.renewSelectedEquipmentItemsHeaderButton);
    this.addHeaderButton(this.cancelMultiSelectHeaderButton);
  }

  private onRenewSelectedEquipmentItems() {
    const equipmentItemsIdsToRenewList: Array<string> = this.medicalEquipmentService.getSelectedEquipmentItemIdsToRenew();
    if (equipmentItemsIdsToRenewList.length === 0) {
      this.notificationService.infoMsg('Please select one or more Equipment Items for renewal');
    } else {
      this.openRenewEquipmentItemsMessageBox();
    }
  }

  private onReturnEquipmentItemsFromLoan() {
    this.isMultiSelectEnabled = true;
    this.removeAllHeaderButtons();
    this.addHeaderButton(this.returnSelectedEquipmentItemsHeaderButton);
    this.addHeaderButton(this.cancelMultiSelectHeaderButton);
  }

  private onReturnSelectedEquipmentItemsFromLoan() {
    const equipmentItemsToReturnList: Array<MedicalEquipmentItemsOnLoan> = this.medicalEquipmentService.getSelectedEquipmentItemsToReturn();

    if (equipmentItemsToReturnList.length === 0) {
      this.notificationService.infoMsg('Please select one or more Equipment Items for return');
    } else {
      this.medicalEquipmentService.returnEquipmentItemsFromLoan(this.medicalEquipmentService.selectedMELoan.id, equipmentItemsToReturnList)
        .pipe(takeUntil(this.destroy$))
        .subscribe(loan => {
          this.medicalEquipmentService.isEquipmentItemAdding = false;
          this.isMultiSelectEnabled = false;
          this.medicalEquipmentService.selectedMELoan = loan;
          this.notificationService.successMsg('Equipment returned from loan');

          this.loadEquipmentItems();

          this.removeAllHeaderButtons();
          this.addHeaderButton(this.addEquipmentItemsHeaderButton);

          if (this.medicalEquipmentService.equipmentItems.length > 0) {
            this.addHeaderButton(this.renewEquipmentItemsHeaderButton);
            this.addHeaderButton(this.returnEquipmentItemsHeaderButton);
          }
        });
    }
  }

  private removeAllHeaderButtons() {
    this.removeHeaderButton(this.addEquipmentItemsHeaderButton);
    this.removeHeaderButton(this.cancelMultiSelectHeaderButton);
    this.removeHeaderButton(this.multiSelectHeaderButton);
    this.removeHeaderButton(this.renewEquipmentItemsHeaderButton);
    this.removeHeaderButton(this.renewSelectedEquipmentItemsHeaderButton);
    this.removeHeaderButton(this.returnEquipmentItemsHeaderButton);
    this.removeHeaderButton(this.returnSelectedEquipmentItemsHeaderButton);
  }

  private removeHeaderButton(lcHeaderButton: LcHeaderButton): void {
    const headerButtons = this.equipmentItemsWrapperSettings.headerButtons;
    const index: number = headerButtons.indexOf(lcHeaderButton);
    if (index !== -1) {
      headerButtons.splice(index, 1);
    }
  }

  private subscribeToRefresh() {
    this.utilService.subscribeToRefresh(this.destroy$,
      this.medicalEquipmentService.refreshEquipmentItemsOnLoanList$,
      this.loadEquipmentItems.bind(this));
  }

  private unSelectAll(): void {
    this.isAllSelected = false;
    this.medicalEquipmentService.equipmentItemsOnLoan.forEach(equipmentItem => equipmentItem['selected'] = false);
  }
}
