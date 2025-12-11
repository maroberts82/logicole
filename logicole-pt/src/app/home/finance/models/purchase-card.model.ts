import {FundingNodeRef} from './funding-node-ref.model';
import {UserProfileRef} from '../../../models/user-profile-ref.model';
import {OrganizationRef} from '@lc-app-models';
import {FundingNode} from './funding-node.model';
import {WorkflowState} from '../../../common-components/lc-workflow/models/workflow-state.model';
import {Metadata} from '../../../models/metadata.model';
import {FundingSourceRef} from './funding-source/funding-source-ref.model';
import {NodeNamesAndCustomer} from '../common/purchase-card.base';
import {WorkflowItem} from '../../../common-components/lc-workflow/models/workflow-item';

export class PurchaseCard implements WorkflowItem {
  public id: string;
  // Purchase Card Name
  public name: string;
  // Profile Name
  public userProfileRef: UserProfileRef;
  public expirationDate: Date;
  public monthlyLimit: number;
  public orderLimit: number;
  // Default to US Bank
  public bankName: string = 'US Bank';
  public deletedBy: UserProfileRef;
  public availableBalance: number;
  // PURCHASE_CARD (P) or PURCHASE_REQUEST_CARD (V)
  public type: string;
  // SUPPLEMENTAL (S), LOG (L), CUSTOMER (C)
  public fundingSourceType: string;
  // OBLIGATIONAL (O), BULK (B)
  public subType: string;
  public managedByOrganizationRef: OrganizationRef;
  public fundingNodeRef: FundingNodeRef;
  public fundingSourceRef: FundingSourceRef;
  // Is this the Primary Card
  public isPrimary: boolean;
  public statementBeginDay: number;
  public statementEndDay: number;
  public isDelinquent: boolean;
  public isActive: boolean;
  // Last 5 digits of the purchase card number
  public reconcileInd: string;
  // What we send to GFEBS - Payment Card name
  public externalName: string;
  public fundingNodes: FundingNode[];
  public workflowState: WorkflowState;
  public _metadata: Metadata;
  public alias: string;
  // 16 digit-card-number
  public cardNumber: string;
  // TODO: Need to confirm cardNumber & confirmCardNumber are equal.  16 digit-card-number confirmed
  public confirmCardNumber: string;
  // If 3, then card needs to be re-validated
  public cardValidationAttempts: number = 0;
  // If 3, then card needs to be re-validated
  public cardVerificationAttempts: number = 0;

  // PT Only
  public expirationDateFormatted: string;
  public currentDate: Date = new Date();
  public nodeNamesAndCustomer: NodeNamesAndCustomer[] = [];
  public approvingOfficial: UserProfileRef;

  constructor(obj?: PurchaseCard) {
    this.id = obj && obj.id;
    this.name = obj && obj.name;
    this.userProfileRef = obj && obj.userProfileRef;
    this.expirationDate = obj && obj.expirationDate;
    this.monthlyLimit = obj && obj.monthlyLimit;
    this.orderLimit = obj && obj.orderLimit;
    this.bankName = obj && obj.bankName || 'US Bank';
    this.deletedBy = obj && obj.deletedBy;
    this.availableBalance = obj && obj.availableBalance;
    this.type = obj && obj.type;
    this.fundingSourceType = obj && obj.fundingSourceType;
    this.subType = obj && obj.subType;
    this.managedByOrganizationRef = obj && obj.managedByOrganizationRef;
    this.fundingNodeRef = obj && obj.fundingNodeRef;
    this.fundingSourceRef = obj && obj.fundingSourceRef;
    this.isPrimary = obj && obj.isPrimary;
    this.statementBeginDay = obj && obj.statementBeginDay || 19;
    this.statementEndDay = obj && obj.statementEndDay || 25;
    this.isDelinquent = obj && obj.isDelinquent;
    this.isActive = obj && obj.isActive;
    this.reconcileInd = obj && obj.reconcileInd;
    this.externalName = obj && obj.externalName;
    this.fundingNodes = obj && obj.fundingNodes;
    this._metadata = obj && obj._metadata;
    this.alias = obj && obj.alias;
    this.cardNumber = obj && obj.cardNumber;
    this.confirmCardNumber = obj && obj.confirmCardNumber;
    if (obj && obj.cardNumber) {
      this.confirmCardNumber = obj.cardNumber;
    }
    this.nodeNamesAndCustomer = obj && obj.nodeNamesAndCustomer;
    this.workflowState = obj && obj.workflowState;
    this.cardValidationAttempts = obj && obj.cardValidationAttempts;
    this.cardVerificationAttempts = obj && obj.cardVerificationAttempts;
    this.approvingOfficial = obj && obj.approvingOfficial;
  }

  public getWorkflowState(): WorkflowState {
    return this.workflowState;
  }

}
