import {Component, Input, OnInit} from '@angular/core';
import {FundingNode} from '../../models/funding-node.model';
import {FinanceAdminService} from '../../services/finance-admin.service';
import {RouteConstants} from '@lc-constants/*';
import {LoggerService, StateNavigationService} from '@lc-services/*';

@Component({
  selector: 'lc-funding-search-item',
  templateUrl: './funding-search-item.component.html',
  styleUrls: ['funding-search-item.component.scss']
})
export class FundingSearchItemComponent implements OnInit {

  @Input() public item: FundingNode;
  @Input() public isParent: boolean = true;
  @Input() public parentName: string;
  @Input() public parentType: string;
  @Input() public i: number;
  @Input() public collapsedDetailFlag: boolean = true;

  constructor(private logger: LoggerService,
              private navigationService: StateNavigationService,
              public financeAdminService: FinanceAdminService) { }

  public ngOnInit() {
  }

  public isAuthorizedOrg() {
    return (this.item && this.item.authorizedOrgs &&
      this.item.authorizedOrgs.length > 0 && this.item.authorizedOrgs[0].nodeRef);
  }

  public nameClicked(rowData: FundingNode) {
    if (rowData.fundingNodeType === 'PROJECT') {
      this.navigationService.navigateToStateWithDataParameters(RouteConstants.FINANCE_DETAIL, {
        fundingSourceId: rowData.fundingSourceRefs[0].id,
      });
    } else {
      this.navigationService.navigateToStateWithDataParameters(RouteConstants.FINANCE_DETAIL, {
        fundingSourceId: rowData['fundingSourceRef'].id,
        fundingNodesFundingNodeId: rowData.id,  // From Funding Search
      });
    }
  }

  public iconChange(i){
    this.collapsedDetailFlag = !this.collapsedDetailFlag;
  }
}
