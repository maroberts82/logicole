import {Component, Input, OnChanges, OnInit, SimpleChanges, ViewChild} from '@angular/core';
import {PurchaseCard} from '../../models/purchase-card.model';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {NodeNamesAndCustomer} from '../../common/purchase-card.base';

@Component({
  selector: 'lc-funding-nodes',
  templateUrl: './funding-nodes.component.html',
})
export class FundingNodesComponent implements OnInit, OnChanges {
  @ViewChild(LcDataWrapperComponent)
  public fundingNodeWrapper: LcDataWrapperComponent;

  @Input() public isLoadingFundingNodes: boolean = false;
  @Input() public fundingNodeDataList: NodeNamesAndCustomer[] = [];
  @Input() public purchaseCard: PurchaseCard;

  public fundingNodeSettings: LcDataWrapperSettings;
  public fundingNodeDisplayData: NodeNamesAndCustomer[] = [];
  constructor() { }

  public ngOnChanges(changes: SimpleChanges) {
    if (this.fundingNodeWrapper && changes && changes.fundingNodeDataList && changes.fundingNodeDataList.currentValue !== changes.fundingNodeDataList.previousValue) {
      this.fundingNodeWrapper.populateDataList(changes.fundingNodeDataList.currentValue);
    }
  }

  public ngOnInit() {
    this.setFundingNodeSettings();
  }

  public trackByNodeNamesAndCustomer(index: number, data: NodeNamesAndCustomer): string {
    return data.id;
  }

  private setFundingNodeSettings() {
    this.fundingNodeSettings = {
      id: 'fundingNodeDataWrapper',
      title: 'Funding Nodes',
      headerButtons: [],
      dataFields: [
        {label: 'Node Name', name: 'nodeName', filterable: true, sortable: true},
        {label: 'Organization Name', name: 'customerName', filterable: true, sortable: true},
      ],
      sortSettings: {
        sortFields: [
          {label: 'Node Name', name: 'nodeName'},
          {label: 'Organization Name', name: 'customerName'},
        ],
        sortDirection: '-',
        defaultSortField: 'nodeName'
      },
      paginationSettings: {
        itemsPerPage: 10
      },
      showExport: false,
    };
  }
}
