import {Injectable} from '@angular/core';
import {AuthenticationService, LoggerService} from '@lc-services/*';
import {Observable, of} from 'rxjs';
import {HttpClient} from '@angular/common/http';
import {ApiService} from '../../../services/api.service';
import {ApiConstants} from '@lc-constants/*';
import {AbiProduct} from '../models/abi-product';
import {AbiSearchResults} from '../models/abi-search-results';
import {map} from 'rxjs/operators';
import {SiteCatalogItem} from '../models/site-catalog-item';
import {SiteEquipmentRecord} from '../models/site-equipment-record';
import {LoaderService} from '../../../services/loader.service';
import {AbiProductApiService} from './abi-product-api.service';

@Injectable(
  {providedIn: 'root'}
)
export class AbiService extends ApiService {

  private serviceName: string = 'AbiService';

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService, protected loaderService: LoaderService, private productApiService: AbiProductApiService) {
    super(ApiConstants.ABI_API, logger, http, authenticationService, loaderService);

    this.logger.debug(`${this.serviceName} - Start`);
  }

  public getAbiProducts(searchValue: string, searchFilters: Array<any>, searchWithinResults: Array<string>, searchOperator: string): Observable<AbiSearchResults> {
    const searchInput = {
      'queryString': searchValue,
      'filters': searchFilters,
      'searchWithinResults': searchWithinResults,
      'operator': searchOperator.toLowerCase()
    };

    return this.post('getABiCatalogRecordESResults', searchInput).pipe(
      map(abiSearchResults => {
        abiSearchResults.hits.fields = this.parseAbiProductSummaryResults(abiSearchResults);
        return abiSearchResults;
      })
    );
  }

  public getProductsInSameProductGroup(abiProduct): Observable<AbiSearchResults> {
    if (abiProduct.productGroup) {
      const searchFilters: Array<any> = [
        {
          'operator': 'or',
          'fieldValues': [
            {'field': 'productGroup', 'value': abiProduct.productGroup}
          ]
        }
      ];

      return this.getAbiProducts('', searchFilters, [], 'AND');
    } else {
      this.logger.error('Product does not have a product group');
      return null;
    }
  }

  public getProductsInSubstituteProductGroup(abiProduct): Observable<AbiSearchResults> {
    if (abiProduct.productSubstituteGroup) {
      const searchFilters: Array<any> = [
        {
          'operator': 'or',
          'fieldValues': [
            {'field': 'productSubstituteGroup', 'value': abiProduct.productSubstituteGroup}
          ]
        }
      ];

      return this.getAbiProducts('', searchFilters, [], 'AND');
    } else {
      this.logger.error('Product does not have a substitute product group');
      return null;
    }
  }

  public getPreferredProducts(abiProduct): Observable<AbiSearchResults> {
    const searchFilters: Array<any> = [
      {
        'operator': 'or',
        'fieldValues': [
          {'field': 'mmcProductIdentifiers', 'value': abiProduct.mmcPreferredProductIdentifier}
        ]
      }
    ];
    return this.getAbiProducts('', searchFilters, [], 'AND');
  }

  public parseAbiProductSummaryResults(abiSearchResults: AbiSearchResults): AbiProduct[] {
    const searchResults = [];

    if (abiSearchResults && abiSearchResults.hits.fields) {
      const abiProductSearchResults = abiSearchResults.hits.fields;
      abiProductSearchResults.forEach(result => {
        const abiProduct: AbiProduct = new AbiProduct();
        for (const key in result) {
          if (result.hasOwnProperty(key)) {
            abiProduct[key] = result[key];
          }
        }

        // set isPreferredProduct (boolean - easier to work with) based on preferredProductIndicator
        if (abiProduct.preferredProductIndicator === 'Y') {
          abiProduct.isPreferredProduct = true;
        }

        // if no productImages came in via database - set to imageNotAvailable
        if (abiProduct.productImages.length === 0) {
          abiProduct.productImages = ['/assets/images/imageNotAvailable.jpg'];
        }

        searchResults.push(abiProduct);
      });
    }

    return searchResults;
  }

  public getSiteCatalogItems(abiProduct: AbiProduct): Observable<any> {
    if (abiProduct.enterpriseProductIdentifier) {
      return this.retrieveSiteCatalogItems('enterprise', abiProduct.enterpriseProductIdentifier).pipe(
        map(result => {
          result.forEach((siteCatalogItem) => {
          });
          return result;
        })
      );
    } else {
      return of();
    }
  }

  public retrieveSiteCatalogItems(identifierType: string, identifier: string): Observable<SiteCatalogItem[]> {
    const site = 'ALL';
    if (identifierType === 'enterprise') {
      return this.productApiService.getSiteCatalogByEnterpriseId(site, identifier);
    } else if (identifierType === 'product') {
      return this.productApiService.getSiteCatalogByProductId(site, identifier);
    } else {
      this.logger.error('Unknown identifierType');
      return null;
    }
  }

  public retrieveSiteEquipmentRecords(enterpriseProductIdentifier: string): Observable<SiteEquipmentRecord[]> {
    const action: string = 'getEquipmentByEnterpriseId?enterpriseProductIdentifier=' + enterpriseProductIdentifier;
    return this.get(action);
  }

  public processBarcodeSearchString(barcodeString: string) {
    let query = 'processBarcodeSearchString?';
    query += 'barcodeString=' + barcodeString;
    return this.get(query);
  }

  public parseBarcodeString(barcodeString: string) {
    return this.get(`parseBarcodeString?barcodeString=${encodeURIComponent(barcodeString)}`, true);
  }

  public getAllBarcodes(barcodeString: string) {
    return this.get(`getAllBarcodes?barcodeString=${barcodeString}`);
  }

  public getGtin14(barcodeString: string) {
    return this.get(`getGtin14?barcodeString=${barcodeString}`);
  }

}
