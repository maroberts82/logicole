import {Component, OnInit, Input, Output, EventEmitter, ViewChild, SimpleChanges, OnChanges} from '@angular/core';
import {FundingCategory} from '../../models/funding-category.model';
import {FinanceAdminService} from '../../services/finance-admin.service';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {Subject} from 'rxjs';
import {take} from 'rxjs/operators';
import {UtilService} from '../../../../services/util.service';
import {FundingNode} from '../../models/funding-node.model';
import {NotificationService} from '@lc-services/*';
import {FinanceValidationService} from '../../services/finance-validation.service';

@Component({
  selector: 'lc-financial-commodities',
  templateUrl: './financial-commodities.component.html',
  styleUrls: ['./financial-commodities.component.scss']
})
export class FinancialCommoditiesComponent implements OnChanges, OnInit {
  private _categories: FundingCategory[];
  private _financialSystemId: string;
  @Input() public fundingNode: FundingNode;
  @Input() public nodeTarget: number;
  @Input() public fundingNodeId: string;
  @Input() public parentCategories: FundingCategory[] = [];
  @Input() public nodeLevel: string;
  @Input() public hasParentTarget: boolean = false;
  @Input() public allowCategoryTargets: boolean = false;
  @Input() public requireCategoryTargets: boolean = false;
  @Input() public balanceFormula: string;
  @Input()
  set categories(categories: FundingCategory[]) {
    if (categories) {
      categories.map(fundingCategory => {
        fundingCategory.parentTarget = this.getParentCategoryTarget(fundingCategory.commodityCodeRef.code);
        fundingCategory.financialCommodityCode = fundingCategory.commodityCodeRef.code;
        return fundingCategory;
      });
    }
    this._categories = categories;
  }
  get categories(): FundingCategory[] {
    return this._categories;
  }
  @Input()
  set financialSystemId(financialSystemId: string) {
    this._financialSystemId = financialSystemId;
    this.financeAdminService.getCommodityCodesByFinancialSystem(financialSystemId)
      .pipe(take(1))
      .subscribe(fundingCategories => {
        this.commodityCodeList = fundingCategories.filter(fundCat => {
          fundCat.financialCommodityCode = fundCat.commodityCodeRef.code;
          fundCat.parentTarget = this.getParentCategoryTarget(fundCat.commodityCodeRef.code);
          fundCat.target = 0.0;
          let foundCat = false;
          for (const category of this.categories) {
            if (fundCat.commodityCodeRef.code === category.commodityCodeRef.code) {
              foundCat = true;
            }
          }
          if (!foundCat) {
            return fundCat;
          }
        });
      });
  }
  get financialSystemId(): string {
    return this._financialSystemId;
  }
  @Output() public callback = new EventEmitter<FundingCategory[]>();
  @Output() public isCommodityDataValid = new EventEmitter<boolean>();
  @ViewChild('financialCommoditiesWrapper', { static: true })
  public financialCommoditiesWrapperComponent: LcDataWrapperComponent;
  public financialCommoditiesWrapperSettings: LcDataWrapperSettings;
  public isCategoryTargetValid: boolean = true;
  public isCategoryTargetTotalValid: boolean = true;
  public isCommodityDataComplete: boolean = false;
  public commodityError: string = '';
  public showNewCommodityCode: boolean = false;
  public showParent: boolean = false;
  public selectedFundingCategory: FundingCategory;
  public selectedCommodityCodes: string[] = [];
  public commodityCodeList: Array<FundingCategory> = [];
  public expandedDetailsFlag: Array<boolean> = [];
  public parentLevel: string = 'NODE';
  public childLevel: string = 'CHILD';
  public financialCommoditiesPagingSelections: Array<number> = [5, 10, 25, 50, 100, 200, 500];
  public parentTarget: number = 0.0;
  public commodityTargetsTotal: number = 0.0;
  public destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(public financeAdminService: FinanceAdminService,
              public financeValidationService: FinanceValidationService,
              public utilService: UtilService,
              public notificationService: NotificationService) {
  }

  public ngOnChanges(changes: SimpleChanges) {
    if (changes && changes.nodeTarget && !changes.nodeTarget.firstChange) {
      this.onCheckFinancialCommodityCodeData();
    }
  }

  public ngOnInit() {
    this.showParent = this.allowCategoryTargets && this.nodeLevel === this.childLevel;
    this.financialCommoditiesWrapperSettings = this.getFinancialCommoditiesWrapperSettings();
  }

  public onCheckFinancialCommodityCodeData() {
    this.checkFinancialCommodityTargets();
    this.checkFinancialCommodityCodeDataComplete();
  }

  public checkFinancialCommodityTargets() {
    this.commodityError = '';
    this.isCategoryTargetTotalValid = true;

    this.commodityTargetsTotal = this.getCommodityTargetsTotal();
    if (this.allowCategoryTargets) {
      if ((this.requireCategoryTargets && this.nodeTarget !== this.commodityTargetsTotal) ||
        (this.commodityTargetsTotal > 0 && this.nodeTarget !== this.commodityTargetsTotal)) {
        this.commodityError = 'Financial Commodity targets must equal parent target amount.';
        this.isCategoryTargetTotalValid = false;
      }
    } else if (this.commodityTargetsTotal > 0) {
      this.commodityError = 'Financial Commodity targets are not allowed.';
      this.isCategoryTargetTotalValid = false;
    }
  }

  private getCommodityTargetsTotal(): number {
    let commodityTargetsTotal = 0.0;
    for (const category of this.categories) {
      category.parentTarget = this.getParentCategoryTarget(category.commodityCodeRef.code);
      commodityTargetsTotal = commodityTargetsTotal + category.target;
    }
    return commodityTargetsTotal;
  }

  public checkFinancialCommodityCodeDataComplete() {
    if (this.isCategoryTargetValid && this.isCategoryTargetTotalValid) {
      this.isCommodityDataComplete = true;
    } else {
      this.isCommodityDataComplete = false;
    }
    this.emitOutput();
  }

  public emitOutput(){
    this.callback.emit(this.categories);
    this.isCommodityDataValid.emit(this.isCommodityDataComplete);
  }

  public onAddFccToFundingNode(){
    this.categories.push(this.selectedFundingCategory);

    // Remove from commodityCodeList, so user cannot add the same
    const index = this.commodityCodeList.indexOf(this.selectedFundingCategory);
    this.commodityCodeList.splice(index, 1);
    this.onCheckFinancialCommodityCodeData();

    // Select next one in the list if it exists
    if (this.commodityCodeList.length > 0) {
      this.selectedFundingCategory = this.commodityCodeList[0];
    }
  }

  public onRemoveFundingNodeFcc(fundingCategory: FundingCategory){
    const index = this.categories.indexOf(fundingCategory);
    this.categories.splice(index, 1);

    // Add back to commodityCodeList, so user can re-select
    this.commodityCodeList.push(fundingCategory);
    this.commodityCodeList = this.utilService.sortByName(this.commodityCodeList, 'financialCommodityCode');

    this.onCheckFinancialCommodityCodeData();
    // Re-select what was deleted from the table
    this.selectedFundingCategory = fundingCategory;
  }

  public onCancelAddFcc() {
    this.showNewCommodityCode = false;
    this.selectedFundingCategory = null;
  }

  public onShowAddFcc() {
    this.selectedFundingCategory = null;
    this.showNewCommodityCode = true;
  }

  public onFinancialCommoditiesDisplayUpdated(data: any): void {
    this.categories = data.length ? data : [];
    this.commodityTargetsTotal = this.getCommodityTargetsTotal()
  }

  public getIsReadOnly(commodityCode: string) {
    if (this.nodeLevel === this.parentLevel) {
      return !this.allowCategoryTargets;
    } else {
      return !(this.allowCategoryTargets && this.getParentCategoryTarget(commodityCode) > 0);
    }
  }

  private getParentCategoryTarget(commodityCode: string) {
    let parentTarget = this.nodeTarget;
    if (this.parentCategories && this.parentCategories.length > 0) {
      const category = this.parentCategories.find(x => x.financialCommodityCode === commodityCode);
      if (category) {
        parentTarget = category.target;
      } else {
        parentTarget = 0.0;
      }
    }
    return parentTarget;
  }

  public hasFundingCategories() {
    return this.categories && this.categories.length > 0;
  }

  public onSelectFcc(fundingCategory: FundingCategory) {
    this.selectedFundingCategory = fundingCategory;
  }

  public iconChange(i) {
    this.expandedDetailsFlag[i] = !this.expandedDetailsFlag[i];
  }

  public setExpandedFlags(param: boolean) {
    this.expandedDetailsFlag = [];
    for (let i = 0; i < this.categories.length; i++){
      this.expandedDetailsFlag.push(param);
    }
  }

  public collapseDetails() {
    this.setExpandedFlags(false);
  }

  public expandDetails() {
    this.setExpandedFlags(true);
  }

  public onValidateAllFundingNodeTargets() {
    this.financeValidationService.validateAllFundingNodeTargets(this.fundingNode)
      .pipe(take(1))
      .subscribe(financeValidationResponse => {
        if (financeValidationResponse.errors && financeValidationResponse.errors.length > 0) {
          this.notificationService.errorMsgWithHtml(this.utilService.formatErrorMessages(financeValidationResponse.errors));
        }

        if (financeValidationResponse.warnings && financeValidationResponse.warnings.length > 0) {
          this.notificationService.warningMsgWithHtml(this.utilService.formatErrorMessages(financeValidationResponse.warnings));
        }
      })
  }

  private getFinancialCommoditiesWrapperSettings(): LcDataWrapperSettings {
    return {
      id: 'financialCommoditiesWrapper',
      title: 'Financial Commodities',
      dataFields: [
        {name: 'financialCommodityCode', label: 'Financial Commodity Code', sortable: true, filterable: true, exportable: true},
        {name: 'name', label: 'Name', sortable: true, filterable: true, exportable: true},
        {name: 'description', label: 'Description', sortable: true, filterable: true, exportable: true},
        {name: 'target', label: 'Target', sortable: true, filterable: true, exportable: true}
      ],
      filterSettings: {
        fields: ['financialCommodityCode', 'name', 'description', 'target']
      },
      sortSettings: {
        sortFields: [
          {name: 'financialCommodityCode', label: 'Financial Commodity Code'},
          {name: 'name', label: 'Name'},
          {name: 'description', label: 'Description'},
          {name: 'target', label: 'Target'}
        ],
        sortDirection: '',
        defaultSortField: 'name'
      },
      paginationSettings: {
        itemsPerPage: 5
      },
      showRefresh: false,
      showExport: false,
      showButtonGroup: false,
      showSelectInput: false,
      isInnerObject: true
    };
  }

  public onCallBack(event: number, cardRecord: FundingCategory) {
    if (event !== undefined) {
      cardRecord.target = event;
      this.onCheckFinancialCommodityCodeData();
    }
  }
}
