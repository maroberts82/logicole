import {Observable, of} from 'rxjs';
import {AbiToSiteRecordLinkResult} from '../models/abi-to-site-record-link-result.model';

export class AbiToSiteRecordLinkManagerApiServiceMock {


  public getByNdc(ndc: string) {
    return of();
  }

  public getByManufacturerNameAndCatalogNumber(manufacturer: string, manufacturerCatalogNumber: string) {
    return of();
  }

  public getByManufacturerCatalogNumber(manufacturerCatalogNumber: string) {
    return of();
  }

  public getByEnterpriseProductIdentifier(enterpriseProductIdentifier: string) {
    return of();
  }

  public getByMmcProductIdentifier(mmcProductIdentifier: string) {
    return of();
  }
  public getByEnterpriseItemIdentifier(enterpriseItemIdentifier: string) {
    return of();
  }

  public updateEnterpriseProductIdentifiersByIds(enterpriseProductIdentifier: string, idList: Array<string>) {
    return of();
  }

  public removeEnterpriseProductIdentifiersByIds(idList: Array<string>): Observable<AbiToSiteRecordLinkResult> {
    return of();
  }

  public doesEnterpriseProductIdentifierExist(enterpriseProductIdentifier: string) {
    return of();
  }

}
