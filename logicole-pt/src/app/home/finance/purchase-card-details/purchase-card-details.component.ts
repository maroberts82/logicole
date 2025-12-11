import {Component, OnInit} from '@angular/core';
import {PurchaseCard} from '../models/purchase-card.model';
import {ElementConstants} from '../../../constants';
import {StateNavigationService} from '../../../services/state-navigation.service';
import {Transition} from '@uirouter/core';
import {FinanceService} from '../services/finance.service';
import {concatMap, finalize, takeUntil, tap} from 'rxjs/operators';
import {PurchaseCardBase} from '../common/purchase-card.base';
import {UtilService} from '../../../services/util.service';
import {NotificationService} from '../../../services/core';
import {PermissionService} from '../../../services/permission.service';
import {PurchaseCardType} from '../enums/purchase-card-type.enum';
import {FinanceAdminService} from '../services/finance-admin.service';
import {UserProfileRef} from '../../../models/user-profile-ref.model';
import {PurchaseCardApiService} from '../services/purchase-card-api.service';

@Component({
  selector: 'lc-purchase-card-details',
  templateUrl: './purchase-card-details.component.html',
})
export class PurchaseCardDetailsComponent extends PurchaseCardBase implements OnInit {
  private isLoadingPurchaseCard: boolean = false;
  public purchaseCard: PurchaseCard;
  public isEditable: boolean = false;
  public hasEditPermission: boolean = false;
  public hasManageUpdatePermission: boolean = false;
  public cardHolderInformationCollapsed: boolean = false;
  public ordersCollapsed: boolean = false;
  public isLoadingApprovingOfficials: boolean = false;
  public approvingOfficialRefs: UserProfileRef[] = [];

  // const used in template
  public ElementConstants = ElementConstants;
  public PurchaseCardType = PurchaseCardType;

  constructor(private navigationService: StateNavigationService,
              private permissionService: PermissionService,
              private transition: Transition,
              public financeService: FinanceService,
              private financeAdminService: FinanceAdminService,
              public notificationService: NotificationService,
              private purchaseCardApiService: PurchaseCardApiService,
              public utilService: UtilService) {
    super(notificationService, utilService);
  }

  public ngOnInit() {
    const transitionParams = this.transition.params();
    if (transitionParams) {
      if (transitionParams.id) {
        this.loadPurchaseCard(transitionParams.id);
      }
      // This occurs when a new PurchaseCard gets created, no need to fetch it again
      if (transitionParams.purchaseCard) {
        this.purchaseCard = transitionParams.purchaseCard;
      }
    }
    this.hasEditPermission = this.permissionService.checkElements(ElementConstants.FINANCE_PURCHASE_CARDS_UPDATE);
    this.hasManageUpdatePermission = this.permissionService.checkElements(ElementConstants.FINANCE_PURCHASE_CARDS_MANAGEMENT_UPDATE);
  }

  private loadPurchaseCard(id: string) {
    // Call API
    if (id) {
      this.isLoadingPurchaseCard = true;
      this.financeService.getPurchaseCardById(id, this.destroy$)
        .pipe(
          tap(purchaseCard => this.purchaseCard = new PurchaseCard(purchaseCard)),
          concatMap(purchaseCard => this.financeAdminService.getDetailNodeList(purchaseCard.fundingSourceRef.id)),
          tap(fundingNodes => this.purchaseCard.nodeNamesAndCustomer = this.mapNodeNamesAndCustomers(fundingNodes)),
          finalize(() => this.isLoadingPurchaseCard = false),
          takeUntil(this.destroy$),
        )
        .subscribe();
    }
  }

  public back() {
    this.navigationService.back();
  }

  public edit() {
    this.isEditable = true;
    this.loadApprovingOfficialUserProfiles();
  }

  public cancel() {
    this.isEditable = false;
  }

  private loadApprovingOfficialUserProfiles(): void {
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


  public update() {
    if (this.isValid()) {
      this.financeService.updatePurchaseCard(this.purchaseCard, this.destroy$)
        .pipe(
          tap(purchaseCard => this.purchaseCard = new PurchaseCard(purchaseCard)),
          concatMap(purchaseCard => this.financeAdminService.getDetailNodeList(purchaseCard.fundingSourceRef.id)),
          tap(fundingNodes => this.purchaseCard.nodeNamesAndCustomer = this.mapNodeNamesAndCustomers(fundingNodes)),
        )
        .subscribe(purchaseCard => {
            // Back to details mode
            this.cancel();

            // Refresh PURCHASE_CARDS screen with updated record
            this.financeService.refreshPurchaseCards$.next(true);
            this.notificationService.successMsg(`Purchase Card ${this.purchaseCard.name} has been updated`);
          },
          error => {
            this.notificationService.errorMsg(`Purchase Card ${this.purchaseCard.name} could not be updated`);
          });
    }
  }

  public onPurchaseCardValidated(purchaseCard: PurchaseCard) {
    this.purchaseCard = purchaseCard;
  }

  public onPurchaseCardVerified(purchaseCard: PurchaseCard) {
    this.purchaseCard = purchaseCard;
  }
}

