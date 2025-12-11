import {Component, EventEmitter, Input, OnChanges, OnInit, Output, SimpleChanges, ViewChild} from '@angular/core';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {FundingSourceRef} from '../../models/funding-source/funding-source-ref.model';
import {PurchaseCard} from '../../models/purchase-card.model';

@Component({
  selector: 'lc-funding-sources',
  templateUrl: './funding-sources.component.html',
  styleUrls: ['./funding-source.component.scss']
})
export class FundingSourcesComponent implements OnInit, OnChanges {
  @ViewChild(LcDataWrapperComponent)
  public fundingSourceWrapper: LcDataWrapperComponent;

  @Input() public isLoadingFundingSources: boolean = false;
  @Input() public fundingSourceDataList: FundingSourceRef[] = [];
  @Input() public purchaseCard: PurchaseCard;
  @Output() public fundingSource: EventEmitter<FundingSourceRef> = new EventEmitter<FundingSourceRef>();

  public fundingSourceSettings: LcDataWrapperSettings;
  public fundingSourceDisplayData: FundingSourceRef[] = [];
  public clicked: Array<boolean> = [];
  constructor() { }

  public ngOnChanges(changes: SimpleChanges) {
    if (this.fundingSourceWrapper && changes && changes.fundingSourceDataList && changes.fundingSourceDataList.currentValue !== changes.fundingSourceDataList.previousValue) {
      this.fundingSourceWrapper.populateDataList(changes.fundingSourceDataList.currentValue);
    }
  }

  public ngOnInit() {
    this.setFundingSourceSettings();
  }

  private setFundingSourceSettings() {
    this.fundingSourceSettings = {
      id: 'fundingSourceDataWrapper',
      title: 'Funding Sources',
      headerButtons: [],
      dataFields: [
        {label: 'Main Account Code', name: 'sloa.mainAccountCode', filterable: true, sortable: true},
        {label: 'Sub Account', name: 'sloa.subAccount', filterable: true, sortable: true},
        {label: 'Department Regular Code', name: 'sloa.departmentRegular', filterable: true, sortable: true},
        {label: 'Starting Period Year', name: 'sloa.startingPeriodYear', filterable: true, sortable: true},
        {label: 'Ending Period Year', name: 'sloa.endingPeriodYear', filterable: true, sortable: true},
        {label: 'Availability Type Code', name: 'sloa.availabilityType', filterable: true, sortable: true},
        {label: 'Reimbursable Code', name: 'sloa.reimbursable', filterable: true, sortable: true},
        {label: 'Budget Line Item Id', name: 'sloa.budgetLineItemId', filterable: true, sortable: true},
        {label: 'Sub Allocation Holder', name: 'sloa.subAllocationHolder', filterable: true, sortable: true},
        {label: 'Agency Disbursing Id', name: 'sloa.agencyDisbursingId', filterable: true, sortable: true},
        {label: 'Agency Accounting Id', name: 'sloa.agencyAccountingId', filterable: true, sortable: true},
        {label: 'Funding Center', name: 'sloa.fundingCenter', filterable: true, sortable: true},
        {label: 'Project (WBS)', name: 'sloa.projectIdentifier', filterable: true, sortable: true},
        {label: 'Activity Id', name: 'sloa.activity', filterable: true, sortable: true},
        {label: 'Functional Area', name: 'sloa.functionalArea', filterable: true, sortable: true},
      ],
      sortSettings: {
        sortFields: [
          {label: 'Main Account Code', name: 'sloa.mainAccountCode'},
          {label: 'Sub Account', name: 'sloa.subAccount'},
          {label: 'Department Regular Code', name: 'sloa.departmentRegular'},
          {label: 'Starting Period Year', name: 'sloa.startingPeriodYear'},
          {label: 'Ending Period Year', name: 'sloa.endingPeriodYear'},
          {label: 'Availability Type Code', name: 'sloa.availabilityType'},
          {label: 'Reimbursable Code', name: 'sloa.reimbursable'},
          {label: 'Budget Line Item Id', name: 'sloa.budgetLineItemId'},
          {label: 'Sub Allocation Holder', name: 'sloa.subAllocationHolder'},
          {label: 'Agency Disbursing Id', name: 'sloa.agencyDisbursingId'},
          {label: 'Agency Accounting Id', name: 'sloa.agencyAccountingId'},
          {label: 'Funding Center', name: 'sloa.fundingCenter'},
          {label: 'Project (WBS)', name: 'sloa.projectIdentifier'},
          {label: 'Activity Id', name: 'sloa.activity'},
          {label: 'Functional Area', name: 'sloa.functionalArea'},
        ],
        sortDirection: '-',
        defaultSortField: 'sloa.startingPeriodYear'
      },
      paginationSettings: {
        itemsPerPage: 10
      },
      showExport: false,
    };
  }

  public onFundingSourceSelected(fundingSourceRef: FundingSourceRef, index: number) {
    this.purchaseCard.fundingSourceRef = fundingSourceRef;
    this.fundingSource.emit(fundingSourceRef);
    // Reset array of previous clicked row
    this.clicked = [];
    this.clicked[index] = true;
  }

  public trackByFundingSourceId(index: number, data: FundingSourceRef): string {
    return data.id;
  }
}
