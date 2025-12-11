import {Component, Input, OnChanges, OnInit, SimpleChanges} from '@angular/core';
import {ProcessingBalance} from '../../models/processing-balance.model';
import {FundingNode} from '../../models/funding-node.model';
import {FieldConfig} from '../../models/field-config.model';
import {FundingNodeChild} from '../../models/funding-node-child.model';
import {IconDisplayMode} from '../../enums/icon-display-mode.enum';

@Component({
  selector: 'lc-detail-item',
  templateUrl: './detail-item.component.html'
})
export class DetailItemComponent implements OnChanges, OnInit {
  @Input() public selectedFund: ProcessingBalance;
  @Input() public fieldConfig: FieldConfig[];
  @Input() public isChild: boolean = false;
  @Input() public balanceFormula: string;

  public fundingNode: FundingNode;
  public fieldOverride: {[field: string]: FieldConfig} = {};

  constructor() { }

  public ngOnChanges(changes: SimpleChanges) {
    if (changes && changes.selectedFund && !changes.selectedFund.firstChange) {
      this.processSelectedFundingNode();
    }
  }

  public ngOnInit() {
    this.processSelectedFundingNode();
  }

  private processSelectedFundingNode() {
    if (this.selectedFund) {
      if (this.isChild) {
        this.fundingNode = this.buildParentFromChild(this.selectedFund.fundingNodeChild);
      } else {
        this.fundingNode = this.selectedFund.fundingNode;
      }
    }

    if (this.fieldConfig) {
      this.fieldConfig.map((config => {
        this.fieldOverride[config.name] = config;
      }));
    }
  }

  private buildParentFromChild(child: FundingNodeChild): FundingNode {
    return new FundingNode(child);
  }
}
