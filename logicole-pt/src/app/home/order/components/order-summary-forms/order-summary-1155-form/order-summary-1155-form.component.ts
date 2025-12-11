import {Component, EventEmitter, Input, OnDestroy, OnInit, Output} from '@angular/core';
import {Subject} from 'rxjs';
import {finalize, takeUntil, tap} from 'rxjs/operators';
import {OrderItemsRecordForm} from '../../../models/order-items-record-form-model';
import {UtilService} from '../../../../../services/util.service';
import {Buyer} from '@lc-buyer-models';
import {BuyerService} from '../../../../organization/organization-role-services-management/buyer/services/buyer.service';
import {SellerService} from '../../../seller/services/seller.service';
import {Seller} from '@lc-seller-models';
import {PurchaseCard} from '../../../../finance/models/purchase-card.model';
import {FinanceService} from '../../../../finance/services/finance.service';
import {PurchaseCardRef} from '../../../../finance/models/purchase-card-ref.model';
import {FinanceAdminService} from '../../../../finance/services/finance-admin.service';

@Component({
  selector: 'lc-order-summary-eleven-fifty-five-form',
  templateUrl: './order-summary-1155-form.component.html',
  styleUrls: ['./order-summary-1155-form.component.scss']
})
export class OrderSummary1155FormComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  @Output()
  public loadComplete: EventEmitter<boolean> = new EventEmitter<boolean>();
  public isLoadComplete: boolean;
  public readonly FONT_SIZE = 8;
  public currentBuyer: Buyer = new Buyer();
  public currentSeller: Seller = new Seller();
  public purchaseCard: PurchaseCard = new PurchaseCard();
  public purchaseCardUsed: boolean = false;
  public deliverToFOB: string;
  public deliverToFOBDate: Date;
  public fundingAppropriation: string;
  public hasDeliveryFOB: boolean = false;
  public isDeliverToFOBDateFormat: boolean = false;
  @Input()
  public totalNumberOfPages: number;
  @Input()
  public reportData: OrderItemsRecordForm;

  constructor(public utilService: UtilService,
              public buyerService: BuyerService,
              public financeService: FinanceService,
              public financeAdminService: FinanceAdminService,
              public sellerService: SellerService) { }

  public ngOnInit(): void {
    if (!this.utilService.isArrayNullOrEmpty(this.reportData.orderItems) && !this.utilService.isNullOrUndefined(this.reportData.orderItems[0]?.orderInformationRef.buyerRef.id)) {
      this.buyerService.getBuyerById(this.reportData.orderItems[0]?.orderInformationRef.buyerRef.id)
        .pipe(takeUntil(this.destroy$))
        .subscribe((response) => {
          this.currentBuyer = response;
        });
      this.getSellerTypeOrderConfiguration();
      if (!this.utilService.isNullOrUndefined(this.reportData.orderItems[0]?.orderInformationRef.purchaseCardRef) && !this.utilService.isNullOrUndefined(this.reportData.orderItems[0]?.orderInformationRef.purchaseCardRef.id)) {
        this.getPurchaseInfo();
      }
      this.getDeliverToFOBDate();
      this.setFundingAppropriation();
    }
    this.loadForm();
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private loadForm(): void {
    this.loadComplete.emit(true);
    this.isLoadComplete = true;
  }

  private getSellerTypeOrderConfiguration() {
    if (!this.utilService.isNullOrUndefined(this.reportData)) {
      this.sellerService.getSellerById(this.reportData.orderItems[0]?.orderInformationRef.sellerRef.id).pipe(
        finalize(() => {
        }),
        takeUntil(this.destroy$))
        .subscribe(result => {
          this.currentSeller = result;
          this.getDeliveryFOB();
        });
    }
  }

  private getPurchaseInfo() {
    this.financeService.getPurchaseCardById(this.reportData?.orderItems[0]?.orderInformationRef?.purchaseCardRef?.id, this.destroy$).pipe(
      tap(purchaseCard => this.purchaseCard = new PurchaseCard(purchaseCard)),
      finalize(() => this.purchaseCardUsed = true),
      takeUntil(this.destroy$),
    )
      .subscribe();
  }

  public getDeliverToFOBDate() {

    if(this.reportData?.orderItems[0]?.isEmergencyOrder) {
      this.deliverToFOB = 'EMERGENCY';
      this.isDeliverToFOBDateFormat = false;
    }else if(this.reportData?.orderItems[0]?.requiredDeliveryDate) {
      this.deliverToFOBDate = this.reportData?.orderItems[0]?.requiredDeliveryDate;
      this.isDeliverToFOBDateFormat = true;
    }else if(this.totalNumberOfPages == 1) {
      this.deliverToFOBDate = new Date (this.reportData?.orderItems[0]?.orderInformationRef?.datePlaced);
      this.deliverToFOBDate.setDate(this.deliverToFOBDate.getDate() + 30);
      this.isDeliverToFOBDateFormat = true;
    }else if(this.totalNumberOfPages > 1) {
      this.deliverToFOB = 'See Below'
      this.isDeliverToFOBDateFormat = false;
    }
  }

  public getDeliveryFOB() {
    if(!this.utilService.isNullOrUndefined(this.currentSeller.freeOnBoard)) {
      if(this.currentSeller.freeOnBoard.includes('Destination')){
        this.hasDeliveryFOB = true;
      }
    }
  }

  public setFundingAppropriation() {
    // TODO: Need to get an appropriation string from Finance with this information rather than hardcoding.
    if (!this.utilService.isNullOrUndefined(this.reportData.orderItems[0]?.fundingNodeRef.fundingSourceRefs[0].sloa.departmentRegular)){
      this.fundingAppropriation = this.reportData.orderItems[0]?.fundingNodeRef.fundingSourceRefs[0].sloa.departmentRegular.slice(this.reportData.orderItems[0]?.fundingNodeRef.fundingSourceRefs[0].sloa.departmentRegular.length - 2);
    }

    if (!this.utilService.isNullOrUndefined(this.reportData.orderItems[0]?.fundingNodeRef.fundingSourceRefs[0].sloa.programYear)){
      this.fundingAppropriation = this.fundingAppropriation + this.reportData.orderItems[0]?.fundingNodeRef.fundingSourceRefs[0].sloa.programYear;
    }

    if (!this.utilService.isNullOrUndefined(this.reportData.orderItems[0]?.fundingNodeRef.fundingSourceRefs[0].sloa.mainAccountCode)){
      this.fundingAppropriation = this.fundingAppropriation + this.reportData.orderItems[0]?.fundingNodeRef.fundingSourceRefs[0].sloa.mainAccountCode + ' ' ;
    } else this.fundingAppropriation = this.fundingAppropriation + ' ';

    if (!this.utilService.isNullOrUndefined(this.reportData.orderItems[0]?.fundingNodeRef.fundingSourceRefs[0].sloa.reimbursable)){
      this.fundingAppropriation = this.fundingAppropriation + this.reportData.orderItems[0]?.fundingNodeRef.fundingSourceRefs[0].sloa.reimbursable + ' ' ;
    } else this.fundingAppropriation = this.fundingAppropriation + ' ';

    if (!this.utilService.isNullOrUndefined(this.reportData.orderItems[0]?.fundingNodeRef.fundingSourceRefs[0].sloa.fundCode)){
      this.fundingAppropriation = this.fundingAppropriation + this.reportData.orderItems[0]?.fundingNodeRef.fundingSourceRefs[0].sloa.fundCode + ' ' ;
    } else this.fundingAppropriation = this.fundingAppropriation + ' ';

    if (!this.utilService.isNullOrUndefined(this.reportData.orderItems[0]?.fundingNodeRef.fundingSourceRefs[0].sloa.agencyAccountingId)){
      this.fundingAppropriation = this.fundingAppropriation + this.reportData.orderItems[0]?.fundingNodeRef.fundingSourceRefs[0].sloa.agencyAccountingId + ' ';
    } else this.fundingAppropriation = this.fundingAppropriation + ' ';

    if (!this.utilService.isNullOrUndefined(this.reportData.orderItems[0]?.fundingNodeRef.fundingSourceRefs[0].owningOrg.organizationIdentifier)){
      this.fundingAppropriation = this.fundingAppropriation + this.reportData.orderItems[0]?.fundingNodeRef.fundingSourceRefs[0].owningOrg.organizationIdentifier + ' ' ;
    } else this.fundingAppropriation = this.fundingAppropriation + ' ';

    if (!this.utilService.isNullOrUndefined(this.reportData.orderItems[0]?.fundingNodeRef.fundingSourceRefs[0].sloa.subAllocationHolder)){
      this.fundingAppropriation = this.fundingAppropriation + this.reportData.orderItems[0]?.fundingNodeRef.fundingSourceRefs[0].sloa.subAllocationHolder + ' ' ;
    } else this.fundingAppropriation = this.fundingAppropriation + ' ';
  }
}
