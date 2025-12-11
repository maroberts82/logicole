import {Directive, EventEmitter, OnDestroy, Output, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {NotificationService} from '@lc-services/*';
import {UtilService} from '../../../services/util.service';
import {NgForm} from '@angular/forms';
import {FundingNode} from '../models/funding-node.model';
import {PurchaseCard} from '../models/purchase-card.model';

export interface NodeNamesAndCustomer {
  id: string;
  nodeName: string;
  nodeType: string;
  targetLevel: string;
  customerName: string;
}

@Directive()
export class PurchaseCardBase implements OnDestroy {
  @Output() public cardNumberCheck: EventEmitter<PurchaseCard> = new EventEmitter<PurchaseCard>();
  @ViewChild('purchaseCardForm') protected purchaseCardForm: NgForm;
  protected destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(public notificationService: NotificationService,
              public utilService: UtilService) { }

  public isValid(): boolean {
    let valid: boolean = false;
    if (this.purchaseCardForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.purchaseCardForm));
    } else {
      valid = true;
    }
    return valid;
  }

  protected mapNodeNamesAndCustomers(fundingNodes: FundingNode[]): NodeNamesAndCustomer[] {
    const nodeNamesAndCustomers: NodeNamesAndCustomer[] = [];
    fundingNodes.map(fundingNode => {
      fundingNode.children.map(childFundingNode => {
        childFundingNode.authorizedOrgs.map(authorizedOrg => {
          nodeNamesAndCustomers.push({
            id: authorizedOrg.nodeRef.id,
            nodeName: childFundingNode.name,
            nodeType: childFundingNode.fundingNodeType,
            targetLevel: childFundingNode.targetLevel,
            customerName: authorizedOrg.nodeRef.name,
          } as NodeNamesAndCustomer);
        });
      });
    });
    return nodeNamesAndCustomers;
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }
}
