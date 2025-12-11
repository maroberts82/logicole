import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {RouteConstants} from '@lc-constants/*';
import {OfferSummary} from '../../models/offer-summary.model';
import {EhrItemSyncService} from '../../services/ehr-item-sync.service';
import {StateNavigationService} from '../../../../../../services/state-navigation.service';
import {EhrSearchCriteria} from '../../../models/ehr-search-criteria.model';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {UtilService} from '../../../../../../services/util.service';
import {NotificationService} from '@lc-services/*';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {NgForm} from '@angular/forms';
import {LcSiteCustomerComponent} from '../../../components/lc-site-customer/lc-site-customer.component';

@Component({
  selector: 'lc-ehr-offer-search',
  templateUrl: './ehr-offer-search.component.html',
  styleUrls: []
})
export class EhrOfferSearchComponent implements OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public ehrOfferSearch: EhrSearchCriteria;
  public searchingOffers: boolean = false;

  @ViewChild('ehrItemSearchForm')
  public ehrItemSearchForm: NgForm;
  @ViewChild('siteCustomerComponent', {static: true})
  private siteCustomerComponent: LcSiteCustomerComponent;

  @ViewChild('itemSyncWrapper', {static: true})
  public itemSyncWrapperComponent: LcDataWrapperComponent;
  public itemSyncWrapperSettings: LcDataWrapperSettings = {
    id: 'itemSyncWrapper',
    title: 'Items',
    titleIcon: 'fas fa-cubes',
    filterSettings: {
      fields: [
        'ehrEnabledString',
        'siteItemIdentifier',
        'enterpriseProductIdentifier',
        'manufacturer',
        'manufacturerCatalogNumber',
        'longItemDescription',
        'unitPrice',
        'hcpcsCode',
        'unspscCode',
      ],
      placeholder: 'Filter...'
    },
    sortSettings: {
      sortFields: [
        {name: 'ehrEnabledString', label: 'EHR Catalog Item'},
        {name: 'siteItemIdentifier', label: 'DMLSS Item ID'},
        {name: 'enterpriseProductIdentifier', label: 'Enterprise Product Identifier'},
        {name: 'manufacturer', label: 'Manufacturer'},
        {name: 'manufacturerCatalogNumber', label: 'Manufacturer Catalog Number'},
        {name: 'longItemDescription', label: 'Long Item Description'},
        {name: 'unitPrice', label: 'Unit Price'},
        {name: 'hcpcsCode', label: 'HCPCS Code'},
        {name: 'unspscCode', label: 'UNSPSC Code'},
      ],
      sortDirection: '',
      defaultSortField: 'enterpriseProductIdentifier'
    },
    exportSettings: {
      columns: [
        {fieldName: 'ehrEnabledString', header: 'EHR Catalog Item'},
        {fieldName: 'siteItemIdentifier', header: 'DMLSS Item ID'},
        {fieldName: 'enterpriseProductIdentifier', header: 'Enterprise Product Identifier'},
        {fieldName: 'manufacturer', header: 'Manufacturer'},
        {fieldName: 'manufacturerCatalogNumber', header: 'Manufacturer Catalog Number'},
        {fieldName: 'longItemDescription', header: 'Long Item Description'},
        {fieldName: 'unitPrice', header: 'Unit Price'},
        {fieldName: 'hcpcsCode', header: 'HCPCS Code'},
        {fieldName: 'unspscCode', header: 'UNSPSC Code'},
      ],
      generateHeaders: true,
      fileName: 'itemSyncData',
      exportAsExcelCsv: true,
    },
    paginationSettings: {
      itemsPerPage: 20
    },
    showRefresh: true
  };

  constructor(public ehrItemSyncService: EhrItemSyncService,
              private navigationService: StateNavigationService,
              private utilService: UtilService,
              private notificationService: NotificationService) {
  }

  public ngOnInit() {
    this.ehrOfferSearch = new EhrSearchCriteria();
    this.ehrOfferSearch.isEhrEnabled = true;
    this.ehrItemSyncService.offerSearchResults = [];
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public searchItems() {
    if (this.isValid()) {
      this.searchingOffers = true;
      this.ehrItemSyncService.getOffersByEHRSearchCriteria(this.ehrOfferSearch)
        .pipe(takeUntil(this.destroy$))
        .subscribe((results) => {
          this.ehrItemSyncService.offerSearchResults = [];
          for (const offer of results) {
            offer.unitPrice = offer.price + offer.packageUnitDescription;
            offer.ehrEnabledString = (offer.isEhrCatalogItem) ? 'Enabled' : 'Disabled';
            this.ehrItemSyncService.offerSearchResults.push(offer);

            if (this.ehrItemSyncService.offerSearchMap.get(offer.enterpriseProductIdentifier)) {
              const items = this.ehrItemSyncService.offerSearchMap.get(offer.enterpriseProductIdentifier);
              items.push(offer);
              this.ehrItemSyncService.offerSearchMap.set(offer.enterpriseProductIdentifier, items);
            } else {
              this.ehrItemSyncService.offerSearchMap.set(offer.enterpriseProductIdentifier, [offer]);
            }
          }
          this.itemSyncWrapperComponent.populateDataList(this.ehrItemSyncService.offerSearchResults);
          this.searchingOffers = false;
        }, () => {
          this.searchingOffers = false;
        });
    }
  }

  public isValid(): boolean {
    let isValid: boolean = true;

    if (this.siteCustomerComponent.siteSelect.invalid) {
      isValid = false;
      this.notificationService.errorMsg('Site is a required field');
    } else if (this.siteCustomerComponent.customerSelect.invalid) {
      isValid = false;
      this.notificationService.errorMsg('Customer is a required field');
    } else if (this.ehrItemSearchForm.invalid) {
      isValid = false;
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.ehrItemSearchForm));
    }
    return isValid;
  }

  public itemSyncDataDisplayUpdated(data: any): void {
    this.ehrItemSyncService.offerSearchResults = data.length ? data : [];
  }

  public trackActiveData(index: number, data: OfferSummary) {
    return data.id;
  }

  public activeDataSelected(data: OfferSummary, i: number): void {
    this.ehrItemSyncService.selectedRowId = i;

    this.ehrItemSyncService.getOfferById(data.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe((offer) => {
        this.ehrItemSyncService.selectedOffer = offer;
        this.navigationService.navigateTo(RouteConstants.EHR_ITEM_SYNC_ITEM_DETAILS);
      });
  }

  public itemEnabledChanged(offer: OfferSummary, i: number) {
    this.ehrItemSyncService.setOfferEhrEnabled(offer.id, offer.isEhrCatalogItem)
      .pipe(takeUntil(this.destroy$))
      .subscribe((item) => {
        offer.isEhrCatalogItem = item.isEhrCatalogItem;
        offer.ehrEnabledString = (item.isEhrCatalogItem) ? 'Enabled' : 'Disabled';
        this.ehrItemSyncService.refreshRelatedItems(offer);
        this.notificationService.successMsg('Item updated');
      });
  }

  public setStatus(status: boolean): void {
    this.ehrOfferSearch.isEhrEnabled = status;
  }

}
