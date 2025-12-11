import {Component, OnDestroy, OnInit} from '@angular/core';
import {EhrItemSyncService} from '../../services/ehr-item-sync.service';
import {UtilService} from '../../../../../../services/util.service';
import {Offer} from '../../models/offer.model';
import {AbiPackagingDetail} from '../../models/abi-packaging-detail.model';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';

@Component({
  selector: 'lc-ehr-new-offer',
  templateUrl: './ehr-new-offer.component.html',
  styleUrls: []
})
export class EhrNewOfferComponent implements OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public newOffer: Offer = new Offer();

  public packagingList: Array<AbiPackagingDetail> = [];
  public selectedPackaging: AbiPackagingDetail;

  public selectedSiteOrgId: string = '';
  public selectedCustomerOrgId: string = '';

  constructor(public ehrItemSyncService: EhrItemSyncService,
              private utilService: UtilService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService) {
  }

  public ngOnInit() {
    this.packagingList = this.ehrItemSyncService.selectedABiRecord.packaging;
    if (!this.utilService.isArrayNullOrEmpty(this.packagingList)) {
      this.selectedPackaging = this.packagingList[0];
    }
    this.newOffer = new Offer();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public saveItem(): void {
    if (this.isValid()) {
      this.buildOfferFromABiRecord();
      this.ehrItemSyncService.buildOfferFromABiCatalog(this.newOffer)
        .pipe(takeUntil(this.destroy$))
        .subscribe((record) => {
          if (record) {
            this.notificationService.successMsg('Item successfully created');
            this.navigationService.back();
          }
        });
    } else {
      this.notificationService.errorMsg('Missing required fields');
    }
  }

  public packagingChanged(): void {

  }

  public isValid(): boolean {
    let valid: boolean = false;

    if (!this.utilService.isNullOrEmpty(this.selectedCustomerOrgId)
      && !this.utilService.isNullOrEmpty(this.selectedSiteOrgId)
      && !this.utilService.isNullOrUndefined(this.selectedPackaging)
      && !this.utilService.isNullOrEmpty(this.newOffer.siteItemIdentifier)
      && !this.utilService.isNullOrEmpty(this.newOffer.price)
      && this.newOffer.price > 0) {
      valid = true;
    }

    return valid;
  }

  private buildOfferFromABiRecord(): void {
    const dateAdded: Date = new Date();

    this.newOffer.enterpriseItemIdentifier = this.ehrItemSyncService.ehrOfferSearch.siteOrgId + this.ehrItemSyncService.selectedABiRecord.enterpriseProductIdentifier;
    this.newOffer.commodityClassName = this.ehrItemSyncService.selectedABiRecord.commodityType;
    this.newOffer.enterpriseProductIdentifier = this.ehrItemSyncService.selectedABiRecord.enterpriseProductIdentifier;
    this.newOffer.nsn = !this.utilService.isArrayNullOrEmpty(this.selectedPackaging.nsn) ? this.selectedPackaging.nsn[0] : null;
    this.newOffer.organizationIdentifier = this.selectedSiteOrgId;
    this.newOffer.siteAddedDate = dateAdded;

    this.newOffer.packageQuantity = this.selectedPackaging.packageQuantity;
    this.newOffer.packageUnit = this.selectedPackaging.packageUnit;
    this.newOffer.packageUnitDescription = this.selectedPackaging.packageUnitDescription;

    this.newOffer.sellerName = 'MEDICAL LOGISTICS ACCOUNT - ' + this.newOffer.organizationIdentifier;
    this.newOffer.sellerProductIdentifier = this.ehrItemSyncService.selectedABiRecord.enterpriseProductIdentifier;
    this.newOffer.sellerType = 'LOG';

    this.newOffer.customerIdentifier = this.selectedCustomerOrgId;
    this.newOffer.productIdentifier = this.ehrItemSyncService.selectedABiRecord.enterpriseProductIdentifier;

    this.newOffer.product = this.utilService.deepCopy(this.ehrItemSyncService.selectedABiRecord);

    this.newOffer.isEhrCatalogItem = true;
    this.newOffer.ehrAddedDate = dateAdded;
    this.newOffer.ehrPackageQuantity = this.selectedPackaging.packageQuantity;
    this.newOffer.ehrPackageUnit = this.selectedPackaging.packageUnit;
    this.newOffer.ehrPrice = this.newOffer.price;
  }

  public comparePackagingById(pack1: AbiPackagingDetail, pack2: AbiPackagingDetail) {
    return pack1 && pack2 ? pack1.enterprisePackageIdentifier === pack2.enterprisePackageIdentifier : pack1 === pack2;
  }
}
