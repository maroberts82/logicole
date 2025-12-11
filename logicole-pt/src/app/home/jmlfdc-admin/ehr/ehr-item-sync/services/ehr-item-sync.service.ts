import {Injectable} from '@angular/core';
import {LoggerService} from '@lc-services/*';
import {OfferApiService} from './offer-api.service';
import {EhrSearchCriteria} from '../../models/ehr-search-criteria.model';
import {Observable} from 'rxjs';
import {OfferSummary} from '../models/offer-summary.model';
import {Offer} from '../models/offer.model';
import {AbiCatalogApiService} from './abi-catalog-api.service';
import {AbiCatalogRecord} from '../models/abi-catalog-record.model';
import {EhrInternalApiService} from '../../services/ehr-internal-api.service';
import {LcDataWrapperComponent} from '@lc-common-components';

@Injectable()
export class EhrItemSyncService {

  private serviceName: string = 'Electronic Health Record Item Sync Service';

  public selectedOffer: Offer = new Offer();
  public selectedABiRecord: AbiCatalogRecord = new AbiCatalogRecord();

  public ehrOfferSearch: EhrSearchCriteria = new EhrSearchCriteria();
  public offerSearchResults: Array<OfferSummary> = [];
  public offerSearchResultsLimit: number = 250; // Matches the limit set in the BT
  public selectedRowId: number;

  public offerSearchMap: Map<string, Array<OfferSummary>> = new Map();

  constructor(private logger: LoggerService,
              private offerApiService: OfferApiService,
              private ehrInternalApiService: EhrInternalApiService,
              private abiCatalogApiService: AbiCatalogApiService) {
    this.logger.debug(`${this.serviceName} - Start`);
  }

  public getOfferById(id: string): Observable<Offer> {
    return this.offerApiService.getOfferById(id);
  }

  public getOffersByEHRSearchCriteria(ehrOfferSearch: EhrSearchCriteria): Observable<Array<OfferSummary>> {
    this.ehrOfferSearch = ehrOfferSearch;
    return this.offerApiService.getOffersByEHRSearchCriteria(ehrOfferSearch);
  }

  public getAbiRecordsByEHRSearchCriteria(ehrSearchCriteria: EhrSearchCriteria): Observable<Array<AbiCatalogRecord>> {
    this.ehrOfferSearch = ehrSearchCriteria;
    return this.abiCatalogApiService.findByEHRSearchCriteria(ehrSearchCriteria);
  }

  public findByNDC(siteOrgId: string, ndc: string) {
    return this.offerApiService.findByNDC(siteOrgId, ndc);
  }

  public findByManufacturerNameAndCatalogNumber(siteOrgId: string, manufacturer: string, manufacturerCatalogNumber: string) {
    return this.offerApiService.findByManufacturerNameAndCatalogNumber(siteOrgId, manufacturer, manufacturerCatalogNumber);
  }

  public findByManufacturerCatalogNumber(siteOrgId: string, manufacturerCatalogNumber: string) {
    return this.offerApiService.findByManufacturerCatalogNumber(siteOrgId, manufacturerCatalogNumber);
  }

  public findByEnterpriseProductIdentifier(siteOrgId: string, customerId: string, enterpriseProductIdentifier: string) {
    return this.offerApiService.findByEnterpriseProductIdentifier(siteOrgId, customerId, enterpriseProductIdentifier);
  }

  public findByMMCId(siteOrgId: string, mmcId: string) {
    return this.offerApiService.findByMMCId(siteOrgId, mmcId);
  }

  public findBySiteItemId(siteOrgId: string, siteItemId: string) {
    return this.offerApiService.findBySiteItemId(siteOrgId, siteItemId);
  }

  public addOffersToEHRCatalog(offerIds: Array<string>): Observable<Array<Offer>> {
    return this.offerApiService.addOffersToEHRCatalog(offerIds);
  }

  public buildOfferFromABiCatalog(offer: Offer): Observable<Offer> {
    return this.offerApiService.buildOfferFromABiCatalog(offer);
  }

  public setOfferEhrEnabled(id: string, isEhrEnabled: boolean): Observable<OfferSummary>  {
    return this.ehrInternalApiService.setOfferEhrEnabled(id, isEhrEnabled);
  }

  public refreshRelatedItems(offer: OfferSummary): void {
    if (offer.isEhrCatalogItem) {
      const relatedItems: Array<OfferSummary> = this.offerSearchMap.get(offer.enterpriseProductIdentifier);
      if (relatedItems) {
        for (const item of relatedItems) {
          if (item.packageUnitDescription !== offer.packageUnitDescription) {
            item.isEhrCatalogItem = false;
            item.ehrEnabledString = (item.isEhrCatalogItem) ? 'Enabled' : 'Disabled';
          }
        }
      }
    }
  }
}
