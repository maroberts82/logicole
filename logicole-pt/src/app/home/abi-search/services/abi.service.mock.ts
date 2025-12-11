import {Observable, of} from 'rxjs';
import {AbiProduct} from '../models/abi-product';
import {AbiSearchResults} from '../models/abi-search-results';
import {map} from 'rxjs/operators';
import {SiteCatalogItem} from '../models/site-catalog-item';
import {SiteEquipmentRecord} from '../models/site-equipment-record';

export class AbiServiceMock {

  constructor() {
  }

  public getAbiProducts(searchValue: string, searchFilters: Array<any>, searchWithinResults: Array<string>, searchOperator: string): Observable<AbiSearchResults> {
    const searchInput = {
      'queryString': searchValue,
      'filters': searchFilters,
      'searchWithinResults': searchWithinResults,
      'operator': searchOperator.toLowerCase()
    };

    return of();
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

      return of();
    } else {
      return of();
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

      return of();
    } else {
      return of();
    }
  }

  public getPreferredProducts(abiProduct): Observable<AbiSearchResults> {
    const product: AbiProduct = new AbiProduct();
    product.preferredProductIndicator = 'Y';
    return of({
      total: 1,
      hits: {
        fields: [product]
      },
      aggregations: {}
    });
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
    if (abiProduct.mmcProductIdentifiers
    ) {
      return this.retrieveSiteCatalogItems('enterprise', abiProduct.enterpriseProductIdentifier).pipe(
        map(result => {
          result.forEach((siteCatalogItem) => {
            siteCatalogItem.displayedSosSerialOneSourceInfo = null;
            siteCatalogItem.displayedSosSerialOnePack = '';
            siteCatalogItem.sources.forEach((source) => {
              if (source.sosSerial === 1) {
                siteCatalogItem.displayedSosSerialOneSourceInfo = source;
                siteCatalogItem.displayedSosSerialOnePack = source.packaging[0].ipPackCd + '/' + source.packaging[0].ipPackQty;
              }
            });
          });
          return result;
        })
      );
    } else {
      return of();
    }
  }

  public retrieveSiteCatalogItems(identifierType: string, identifier: string): Observable<SiteCatalogItem[]> {
    if (identifierType === 'enterprise') {
      const action: string = 'getSiteCatalogByEnterpriseId?enterpriseProductIdentifier=' + identifier;
      return of();
    } else if (identifierType === 'product') {
      const action: string = 'getSiteCatalogByProductId?productSeqId=' + identifier;
      return of();
    } else {
      return null;
    }
  }

  public retrieveSiteEquipmentRecords(enterpriseProductIdentifier: string): Observable<SiteEquipmentRecord[]> {
    const action: string = 'getEquipmentByEnterpriseId?enterpriseProductIdentifier=' + enterpriseProductIdentifier;
    return of();
  }

}
