import {Component, OnInit} from '@angular/core';
import {finalize, takeUntil} from 'rxjs/operators';
import {DmlesDatePipe} from '../../../pipes/dmles-date.pipe';
import {RouteConstants} from '../../../constants';

import {FinanceAdminService} from '../services/finance-admin.service';
import {FinanceService} from '../services/finance.service';
import {NotificationService, ProfileService, StateNavigationService} from '../../../services/core';
import {PermissionService} from '../../../services/permission.service';
import {PurchaseCardApiService} from '../services/purchase-card-api.service';
import {UtilService} from '../../../services/util.service';

import {FundingSourceRef} from '../models/funding-source/funding-source-ref.model';
import {FundingSourceType} from '../enums/funding-source-type.enum';
import {OrganizationRef} from '@lc-app-models';
import {PurchaseCard} from '../models/purchase-card.model';
import {PurchaseCardSubType, PurchaseCardType} from '../enums/purchase-card-type.enum';
import {NodeNamesAndCustomer, PurchaseCardBase} from '../common/purchase-card.base';
import {UserProfileRef} from '../../../models/user-profile-ref.model';
import {Operator} from '../../../directives/lc-cross-field-validator.directive';

@Component({
  selector: 'lc-purchase-card-new',
  templateUrl: './purchase-card-new.component.html',
})
export class PurchaseCardNewComponent extends PurchaseCardBase implements OnInit {
  private customerFundingSources: FundingSourceRef[] = [];
  private supplementalFundingSources: FundingSourceRef[] = [];
  private logFundingSources: FundingSourceRef[] = [];

  public cardTypeOptions: string[] = [];
  public cardSubTypeOptions: string[] = [];
  public cardFundingSourceTypeOptions: string[] = [];
  public fundingSources: FundingSourceRef[] = [];
  public establishedDate: Date;
  public purchaseCard: PurchaseCard = new PurchaseCard();
  public cardHolderInformationCollapsed: boolean = false;
  public ordersCollapsed: boolean = false;
  public userProfileRefs: UserProfileRef[] = [];
  public approvingOfficialRefs: UserProfileRef[] = [];
  public selectedCardType: string;
  public selectedCardSubType: string;
  public selectedFundingSourceType: string;
  public customers: OrganizationRef[] = [];
  public isLoadingUserProfiles: boolean = false;
  public isLoadingPurchaseCardTypes: boolean = false;
  public isLoadingPurchaseCardSubTypes: boolean = false;
  public isLoadingPurchaseCardFundingSourceTypes: boolean = false;
  public isLoadingApprovingOfficials: boolean = false;
  public isLoadingFundingSources: boolean = false;
  public isLoadingFundingNodes: boolean = false;

  public fundingSourceDataList: FundingSourceRef[] = [];
  public fundingNodeDataList: NodeNamesAndCustomer[] = [];
  public nodeNamesAndCustomer: NodeNamesAndCustomer[] = [];
  public isFundingSourceRequired: boolean = true;

  // const used in template
  public PurchaseCardType = PurchaseCardType;
  public Operator = Operator;
  public expirationMinDate: Date = new Date();

  constructor(private datePipe: DmlesDatePipe,
              private currentProfileService: ProfileService,
              public notificationService: NotificationService,
              public utilService: UtilService,
              private financeService: FinanceService,
              private navigationService: StateNavigationService,
              private permissionService: PermissionService,
              private purchaseCardApiService: PurchaseCardApiService,
              private financeAdminService: FinanceAdminService) {
    super(notificationService, utilService);
  }

  public ngOnInit() {
    this.setExpirationMinDate();
    this.setDefaultEstablishedDate();
    this.loadCardholderUserProfiles();
    this.loadFundingSources();
    this.loadPurchaseCardTypes();
    this.loadPurchaseCardSubTypes();
    this.loadPurchaseCardFundingSourceTypes();
  }

  private setExpirationMinDate() {
    // Add a day
    this.expirationMinDate.setDate(this.expirationMinDate.getDate() + 1);
  }

  private setDefaultEstablishedDate() {
    this.establishedDate = this.datePipe.transform(new Date());
  }

  private loadPurchaseCardTypes(): void {
    this.isLoadingPurchaseCardTypes = true;
    this.purchaseCardApiService.getPurchaseCardTypes()
      .pipe(
        finalize(() => this.isLoadingPurchaseCardTypes = false),
        takeUntil(this.destroy$),
      )
      .subscribe((cardTypeOptions) => {
        if (cardTypeOptions && cardTypeOptions.length > 0) {
          this.cardTypeOptions = cardTypeOptions;
        }
      });
  }

  private loadPurchaseCardSubTypes(): void {
    this.isLoadingPurchaseCardSubTypes = true;
    this.purchaseCardApiService.getPurchaseCardSubTypes()
      .pipe(
        finalize(() => this.isLoadingPurchaseCardSubTypes = false),
        takeUntil(this.destroy$),
      )
      .subscribe((cardSubTypeOptions) => {
        if (cardSubTypeOptions && cardSubTypeOptions.length > 0) {
          this.cardSubTypeOptions = cardSubTypeOptions;
        }
      });
  }

  private loadPurchaseCardFundingSourceTypes(): void {
    this.isLoadingPurchaseCardFundingSourceTypes = true;
    this.purchaseCardApiService.getPurchaseCardFundingSourceTypes()
      .pipe(
        finalize(() => this.isLoadingPurchaseCardFundingSourceTypes = false),
        takeUntil(this.destroy$),
      )
      .subscribe((cardFundingSourceTypeOptions) => {
        if (cardFundingSourceTypeOptions && cardFundingSourceTypeOptions.length > 0) {
          this.cardFundingSourceTypeOptions = cardFundingSourceTypeOptions;
        }
      });
  }

  private loadCardholderUserProfiles(): void {
    const currentNodeRef = this.currentProfileService.selectedProfile.currentNodeRef;
    if (currentNodeRef) {
      this.isLoadingUserProfiles = true;
      this.purchaseCardApiService.getApprovedCardholderProfiles()
        .pipe(
          finalize(() => this.isLoadingUserProfiles = false),
          takeUntil(this.destroy$),
        )
        .subscribe((userProfileRefs) => {
          if (userProfileRefs && userProfileRefs.length > 0) {
            this.userProfileRefs = userProfileRefs;
          }
        });
    }
  }

  public loadApprovingOfficialUserProfiles(): void {
    this.isLoadingApprovingOfficials = true;
    this.purchaseCardApiService.getApprovingOfficials(this.purchaseCard.userProfileRef)
      .pipe(
        finalize(() => this.isLoadingApprovingOfficials = false),
        takeUntil(this.destroy$),
      )
      .subscribe((approvingOfficialProfileRefs) => {
        if (approvingOfficialProfileRefs && approvingOfficialProfileRefs.length > 0) {
          this.approvingOfficialRefs = approvingOfficialProfileRefs;
        }
      });
  }

  private loadFundingSources() {
    this.isLoadingFundingSources = true;

    this.financeAdminService.getFundingSourceList()
      .pipe(takeUntil(this.destroy$))
      .subscribe(fundingSources => {
        if (fundingSources && fundingSources.length > 0) {
          this.isLoadingFundingSources = false;

          // Map to fundingSourceRefs
          const fundingSourceRefs = fundingSources.map(fundingSource => new FundingSourceRef(<FundingSourceRef>fundingSource));

          this.customerFundingSources = fundingSourceRefs.filter(fundingSourceRef =>
              fundingSourceRef.subType.toUpperCase() === FundingSourceType.ADMINISTRATIVE.toUpperCase()
              || fundingSourceRef.subType.toUpperCase() === FundingSourceType.TRANSPORTATION.toUpperCase());
          this.logFundingSources = fundingSourceRefs.filter(fundingSourceRef => fundingSourceRef.subType.toUpperCase() === FundingSourceType.STOCK.toUpperCase());
          this.supplementalFundingSources = fundingSourceRefs.filter(fundingSourceRef => fundingSourceRef.subType.toUpperCase() === FundingSourceType.SUPPLEMENTAL.toUpperCase());
        }
      });
  }

  public onCardTypeValueChange(cardTypeOption: string) {
    // User selected "x" to clear values
    if (!cardTypeOption) {
      this.resetFundingSourcesAndNodes();
    } else {
      this.selectedCardType = cardTypeOption;

      // CardType: Purchase Request Card, CardSubType: Obligational, FundingSourceType: LOG || Customer || Supplemental.
      // PR Card type is not associated to a Funding Source (LOA) or customer ID and Funding Nodes.
      if (cardTypeOption === PurchaseCardType.PURCHASE_REQUEST_CARD) {
        // Reset FundingSource & FundingNode, since the card type is not associated with source & fund.
        this.resetFundingSourcesAndNodes();
        this.isFundingSourceRequired = false;
      } else {
        this.isFundingSourceRequired = true;
        this.verifyFundingSourceAndNodeSelections();
      }
    }
  }

  public onCardSubTypeValueChange(cardSubTypeOption: string) {
    // User selected "x" to clear values
    if (!cardSubTypeOption) {
      this.resetFundingSourcesAndNodes();
    } else {
      this.selectedCardSubType = cardSubTypeOption;
      this.verifyFundingSourceAndNodeSelections();
    }
  }

  public onFundingSourceTypeValueChange(fundingSourceTypeOption: string) {
    // User selected "x" to clear values
    if (!fundingSourceTypeOption) {
      this.resetFundingSourcesAndNodes();
    } else {
      this.selectedFundingSourceType = fundingSourceTypeOption;
      this.verifyFundingSourceAndNodeSelections();
    }
  }

  private verifyFundingSourceAndNodeSelections() {
    const purchaseCard = this.purchaseCardForm.value as PurchaseCard;

    // Make sure all Card Type, Card Sub Type & Funding Source Type are selected before making a decision
    const typesValid = (!!purchaseCard.type && !!purchaseCard.subType && !!purchaseCard.fundingSourceType);
    if (!typesValid) {
      return;
    }

    // If Purchase Request Card, rules do not apply
    if (purchaseCard.type === PurchaseCardType.PURCHASE_REQUEST_CARD) {
      return;
    }

    // Rules
    // Rule (1)
    // CardType: Purchase Card, CardSubType: Bulk, FundingSourceType: LOG.
    // System automatically defaults to LOG Funding Source (whether it is SF or OM) and auto displays the associated LOG Funding Node (expense center).
    if (purchaseCard.type === PurchaseCardType.PURCHASE_CARD
      && purchaseCard.subType === PurchaseCardSubType.BULK
      && purchaseCard.fundingSourceType === FundingSourceType.LOG) {
      // Question: One Stock Fund (SF) or Operations & Maintenance (OM) per organization?
      this.resetFundingSourcesAndNodes();
      this.setFundingSources(this.logFundingSources);
    }

    // Rule (2)
    // CardType: Purchase Card, CardSubType: Bulk, FundingSourceType: Customer.
    // System displays list of active Funding Sources (LOA) with type code of customer and auto displays all customer ID and
    // Funding Node (expense centers) combinations that are associated to the selected Funding Source (LOA).
    if (purchaseCard.type === PurchaseCardType.PURCHASE_CARD
      && purchaseCard.subType === PurchaseCardSubType.BULK
      && purchaseCard.fundingSourceType === FundingSourceType.CUSTOMER) {
      this.resetFundingSourcesAndNodes();
      this.setFundingSources(this.customerFundingSources);
    }

    // Rule (3)
    // CardType: Purchase Card, CardSubType: Bulk, FundingSourceType: Supplemental.
    // System automatically defaults to the LOG Supplemental Funding Source (LOA) if only one exists and displays a list of
    // Supplemental Funds if more than one exists. System auto displays the associated Supplemental Funding Node upon assigning/selecting the Supplemental Funding Source.
    if (purchaseCard.type === PurchaseCardType.PURCHASE_CARD
      && purchaseCard.subType === PurchaseCardSubType.BULK
      && purchaseCard.fundingSourceType === FundingSourceType.SUPPLEMENTAL) {
      // TODO:  Need data for Supplemental funds
      this.resetFundingSourcesAndNodes();
      this.setFundingSources(this.supplementalFundingSources);
    }

    // Rule (4)
    // CardType: Purchase Card, CardSubType: Obligational, FundingSourceType: LOG.
    // System automatically defaults to LOG Funding Source (whether it is SF or OM) and auto displays the associated LOG Funding Node (expense center).
    if (purchaseCard.type === PurchaseCardType.PURCHASE_CARD
      && purchaseCard.subType === PurchaseCardSubType.OBLIGATIONAL
      && purchaseCard.fundingSourceType === FundingSourceType.LOG) {
      // Question: One Stock Fund (SF) or Operations & Maintenance (OM) per organization?
      this.resetFundingSourcesAndNodes();
      this.setFundingSources(this.logFundingSources);
    }

    // Rule (5)
    // CardType: Purchase Card, CardSubType: Obligational, FundingSourceType: Customer.
    // System displays list of active Funding Sources (LOA) with type code of customer and auto displays all customer ID and
    // Funding Node (expense center) combinations that are associated to the selected Funding Source.
    if (purchaseCard.type === PurchaseCardType.PURCHASE_CARD
      && purchaseCard.subType === PurchaseCardSubType.OBLIGATIONAL
      && purchaseCard.fundingSourceType === FundingSourceType.CUSTOMER) {
      this.resetFundingSourcesAndNodes();
      this.setFundingSources(this.customerFundingSources);
    }

    // Rule (???)
    // No use case for this combo
    if (purchaseCard.type === PurchaseCardType.PURCHASE_CARD
      && purchaseCard.subType === PurchaseCardSubType.OBLIGATIONAL
      && purchaseCard.fundingSourceType === FundingSourceType.SUPPLEMENTAL) {
      this.resetFundingSourcesAndNodes();
      // TODO:  Need data for Supplemental funds
      this.setFundingSources(this.supplementalFundingSources);
    }
  }

  private resetFundingSourcesAndNodes() {
    this.setFundingSources([]);
    this.setFundingNodes([]);
  }

  public onCancelCreatePurchaseCard() {
    this.navigationService.back();
  }

  public onSavePurchaseCard() {
    if (this.isValid()) {
      this.purchaseCard.managedByOrganizationRef = this.currentProfileService.selectedAccess;

      // Assign monthlyLimit to availableBalance
      this.purchaseCard.availableBalance = this.purchaseCard.monthlyLimit;
      this.financeService.createPurchaseCard(this.purchaseCard, this.destroy$)
        .subscribe(purchaseCard => {
          // Refresh PURCHASE_CARDS screen with new record
          this.financeService.refreshPurchaseCards$.next(true);

          // Goto Details page showing Workflow and in non-edit mode
          this.navigateToPurchaseCardDetails(new PurchaseCard(purchaseCard));
        },
        error => {
          this.notificationService.errorMsg(`Purchase Card ${this.purchaseCard.name} could not be created`);
        });
    }
  }

  public navigateToPurchaseCardDetails(purchaseCard: PurchaseCard) {
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.FINANCE_PURCHASE_CARD_DETAILS, {
      'id': null,
      'purchaseCard': purchaseCard,
      'edit': false,
    }).
    then(_ => {
      this.notificationService.successMsg(`Purchase Card ${purchaseCard.name} has been created`);
    });
  }

  private setFundingSources(fundingSources: FundingSourceRef[]) {
    this.fundingSourceDataList = [...fundingSources];

    // If only one funding source, pre-select it
    if (this.fundingSourceDataList.length === 1) {
      const fundingSourceRef = this.fundingSourceDataList[0];
      this.purchaseCard.fundingSourceRef = fundingSourceRef;
      this.onFundingSource(fundingSourceRef);
    }
  }

  private setFundingNodes(nodeNamesAndCustomer: NodeNamesAndCustomer[]) {
    this.purchaseCard.nodeNamesAndCustomer = this.fundingNodeDataList = [...nodeNamesAndCustomer];
  }

  public onFundingSource(fundingSourceRef: FundingSourceRef) {
    this.isLoadingFundingNodes = true;
    this.financeAdminService.getDetailNodeList(fundingSourceRef.id)
      .subscribe(fundingNodes => {
        this.nodeNamesAndCustomer = this.mapNodeNamesAndCustomers(fundingNodes);
        if (this.nodeNamesAndCustomer) {
          this.setFundingNodes(this.nodeNamesAndCustomer);
        }
        this.isLoadingFundingNodes = false;
      });
  }
}
