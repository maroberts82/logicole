import {AfterViewInit, Component, OnDestroy, OnInit, QueryList, ViewChild, ViewChildren} from '@angular/core';
import {Subject, Subscription} from 'rxjs';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcMessageBoxComponent} from '@lc-common-components';
import {MessageBoxConfiguration} from '@lc-app-models';
import {takeUntil} from 'rxjs/operators';
import {LoginService, NotificationService} from '@lc-services/*';
import {ElementConstants} from '@lc-constants/*';
import {PopoverDirective} from 'ngx-bootstrap/popover';
import {PermissionService} from '../../../../../../services/permission.service';
import {UtilService} from '../../../../../../services/util.service';
import {StringArrayConcatPipe} from '../../../../../../pipes/string-array-concat.pipe';
import {CmmsExpenseCenter} from '../../../../../work-orders/models/cmms-expense-center.model';
import {FundingNodeRef} from '../../../../../finance/models/funding-node-ref.model';
import {WorkOrdersApiService} from '../../../../../work-orders/services/work-orders-api.service';
import {RealPropertyFundingNodeSummary} from '../../../../../real-property/models/real-property-funding-node-summary.model';

@Component({
  selector: 'lc-cmms-expense-center',
  templateUrl: './cmms-expense-center.component.html'
})
export class CmmsExpenseCenterComponent implements OnInit, OnDestroy, AfterViewInit {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public lookupTypeText = 'External CMMS Expense Center';
  public loadingData: boolean = false;
  public lookups: Array<CmmsExpenseCenter>;
  public editLookups: Array<CmmsExpenseCenter>;
  public editRow: CmmsExpenseCenter = null;
  public isDefaultAtEditStart: boolean;
  public lookup: CmmsExpenseCenter = null;
  public lookupForDeletion: CmmsExpenseCenter = new CmmsExpenseCenter();
  public lookupTitleText = `Add ${this.lookupTypeText}`;
  public projectCenterOptions: Array<any> = [];
  public expenseCenterOptions: Array<any> = [];
  private popoverSubscriptions: Subscription[] = [];

  @ViewChildren(PopoverDirective) public popovers: QueryList<PopoverDirective>;

  @ViewChild('messageBox', {static: true})
  public messageBox: LcMessageBoxComponent;
  public messageConfig: MessageBoxConfiguration = {
    showYesNoButtons: true,
    showOkCancelButtons: false,
    showCloseButton: false
  };

  @ViewChild('cmmsExpenseCenterLookupWrapper', {static: true})
  public lookupWrapperComponent: LcDataWrapperComponent;

  public wrapperSettings: LcDataWrapperSettings = {
    id: 'lookupWrapper',
    title: 'External CMMS Expense Centers',
    dataFields: [
      {name: 'expenseCenterId', label: 'External CMMS Expense Center ID', sortable: true, filterable: true, exportable: false},
      {name: 'expenseCenterDescription', label: 'External CMMS Expense Center Description', sortable: true, filterable: true, exportable: false},
      {name: 'fiscalYear', label: 'Fiscal Year', sortable: true, filterable: true, exportable: false},
      {name: 'projectCenterSelectedOptionFormatted', label: 'Project Center', sortable: true, filterable: true, exportable: false},
      {name: 'expenseCenterSelectedOptionFormatted', label: 'Expense Center', sortable: true, filterable: true, exportable: false},
      {name: 'managedByNodeRef.name', label: 'Managed By', sortable: true, filterable: true, exportable: false},
      {name: 'isDefaultFormatted', label: 'Default', sortable: true, filterable: true, exportable: false}
    ],
    showExport: false,
    paginationSettings: {
      itemsPerPage: 200
    }
  };
  public hasManageExpenseCenterPermission: boolean;
  public expenseCenterPagingSelections: Array<number> = [25, 50, 100, 200, 500];

  constructor(private notificationService: NotificationService,
              private workOrdersApiService: WorkOrdersApiService,
              private permissionService: PermissionService,
              private utilService: UtilService,
              private loginService: LoginService,
              private stringArrayConcatPipe: StringArrayConcatPipe) {
  }

  public ngOnInit(): void {
    this.getAllLookups();
    this.loadProjectCenters();
    this.hasManageExpenseCenterPermission = this.permissionService.checkElements(ElementConstants.WORK_ORDERS_CMMS_EXPENSE_CENTERS_MANAGE);
  }

  public ngAfterViewInit() {
    this.populateDataWrapper();
    this.processPopoverChanges(this.popovers);

    this.popovers.changes
      .pipe(takeUntil(this.destroy$))
      .subscribe(popovers => {
        this.processPopoverChanges(popovers);
      });
  }

  private processPopoverChanges(popovers: QueryList<PopoverDirective>): void {
    this.popoverSubscriptions.forEach(subscription => subscription.unsubscribe());
    this.popoverSubscriptions = [];

    popovers.forEach((popover: PopoverDirective) => {
      this.popoverSubscriptions.push(popover.onShown
        .pipe(takeUntil(this.destroy$))
        .subscribe(() => {
          popovers
            .filter(p => p !== popover)
            .forEach(p => p.hide());
        }));
    });
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public trackLookups(index: number, record: CmmsExpenseCenter): string {
    return record.id;
  }

  public isEditingThisRow(record: CmmsExpenseCenter): boolean {
    return this.editRow && this.editRow.id === record.id;
  }

  public isEditingAnyRow(): boolean {
    return this.editRow !== null;
  }

  public editClicked(record: CmmsExpenseCenter): void {
    record.expenseCenterSelectedOption = new RealPropertyFundingNodeSummary();
    record.expenseCenterSelectedOption.id = record.expenseFundingNodeRef.id;
    record.projectCenterSelectedOption = new RealPropertyFundingNodeSummary();
    record.projectCenterSelectedOption.id = record.projectFundingNodeRef.id;
    this.loadExpenseCenters(record.projectFundingNodeRef.id);
    this.editRow = record;
    this.isDefaultAtEditStart = this.editRow.isDefault;
    this.editLookups = this.lookups.map(obj => new CmmsExpenseCenter(obj));
  }

  public saveClicked(lookup: CmmsExpenseCenter): void {
    this.saveLookup(lookup);
  }

  public cancelClicked(): void {
    this.editRow = null;
    this.getAllLookups();
  }

  public getAllLookups(): void {
    this.loadingData = true;
    this.workOrdersApiService.getCmmsExpenseCenters()
      .pipe(takeUntil(this.destroy$))
      .subscribe(lookups => {
        this.lookups = lookups;
        this.lookups.forEach(record => {
          record.projectCenterSelectedOptionFormatted = this.utilService.formatValueDashValue(record.projectFundingNodeRef.name, record.projectFundingNodeRef.description);
          record.expenseCenterSelectedOptionFormatted = this.utilService.formatValueDashValue(record.expenseFundingNodeRef.name, record.expenseFundingNodeRef.description);
          if (record.isDefault){
            record.isDefaultFormatted = 'Yes';
          } else {
            record.isDefaultFormatted = 'No';
          }

        });
        this.populateDataWrapper();
        this.loadingData = false;
      });
  }

  public populateDataWrapper(): void {
    this.lookupWrapperComponent.populateDataList(this.lookups);
  }

  public dataDisplayUpdated(data: CmmsExpenseCenter[]): void {
    this.lookups = data || [];
  }

  public setDeletionLookup(lookup: CmmsExpenseCenter): void {
    this.lookupForDeletion = lookup;
    this.messageBox.showDialog();
  }

  public confirmDeletion(value): void {
    if (value === 'Yes') {
      this.deleteLookup(this.lookupForDeletion);
    } else {
      this.lookupForDeletion = new CmmsExpenseCenter();
    }
  }

  public deleteLookup(record: CmmsExpenseCenter): void {
    this.loadingData = true;
    this.workOrdersApiService.deleteCmmsExpenseCenter(record.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe(_ => {
        this.getAllLookups();
        this.loadingData = false;
        this.notificationService.successMsg('External CMMS Expense Center deleted successfully');
      });
  }

  public saveLookup(lookup: CmmsExpenseCenter): void {
      this.loadingData = true;
      this.workOrdersApiService.updateCmmsExpenseCenter(lookup)
        .pipe(takeUntil(this.destroy$))
        .subscribe(_ => {
          this.editRow = null;
          this.editLookups = null;
          this.loadingData = false;
          this.notificationService.successMsg('External CMMS Expense Center saved successfully');
          this.getAllLookups();
        });
  }

  public addLookup(): void {
    this.lookup = new CmmsExpenseCenter();
    this.lookup.projectFundingNodeRef = new FundingNodeRef();
    this.lookup.expenseFundingNodeRef = new FundingNodeRef();
    this.lookup.projectCenterSelectedOption = new RealPropertyFundingNodeSummary();
    this.lookup.expenseCenterSelectedOption = new RealPropertyFundingNodeSummary();
  }

  public addingLookup(): boolean {
    return this.lookup === null;
  }

  public saveNewLookup(): void {
    this.loadingData = true;
    this.workOrdersApiService.createCmmsExpenseCenter(this.lookup)
      .pipe(takeUntil(this.destroy$))
      .subscribe(_ => {
        this.lookup = null;
        this.getAllLookups();
        this.loadingData = false;
        this.notificationService.successMsg('External CMMS Expense Center created successfully');
      });
  }

  public cancelSaveNewLookup(): void {
    this.lookup = null;
  }

  public getDeletionConfirmationMessage(): string {
    return `Are you sure you want to delete ${this.lookupForDeletion.expenseCenterId}`;
  }

  public loadProjectCenters() {
    const organizationId = this.loginService.getCurrentUser().profile.currentNodeRef.id;
    this.workOrdersApiService.getProjectFundingNodeSummaries(organizationId)
      .pipe(
        takeUntil(this.destroy$)
      ).subscribe(fundingNodes => {
      this.projectCenterOptions = this.utilService
        .sortByName(fundingNodes, 'name')
        .map(node => {
          return {
            ...node,
            optionValue: this.stringArrayConcatPipe.transform([node.name, node.description], ' - ')
          };
        });
    });
  }

  private loadExpenseCenters(expenseId: string)  {
    this.workOrdersApiService.getExpenseFundingNodeSummaries(expenseId)
      .pipe(
        takeUntil(this.destroy$)
      ).subscribe(fundingNodes => {
      this.expenseCenterOptions = this.utilService.sortByName(fundingNodes, 'name')
        .map(node => {
          return {
            ...node,
            optionValue: this.stringArrayConcatPipe.transform([node.name, node.description], ' - ')
          };
        });
    });
  }

  public projectCenterValueChanged(projectCenter: RealPropertyFundingNodeSummary, record: CmmsExpenseCenter) {
    if (projectCenter) {
      record.projectFundingNodeRef.id = projectCenter.id;
      this.loadExpenseCenters(projectCenter.id);
      record.expenseCenterSelectedOption = new RealPropertyFundingNodeSummary();
    } else {
      record.expenseCenterSelectedOption = new RealPropertyFundingNodeSummary();
    }
  }

  public expenseCenterValueChanged(expenseCenter: FundingNodeRef, record: CmmsExpenseCenter) {
    if (expenseCenter) {
     record.expenseFundingNodeRef.id = expenseCenter.id;
    }
  }

}
