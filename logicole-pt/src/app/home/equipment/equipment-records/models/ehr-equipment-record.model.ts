import {EhrProduct} from './ehr-product.model';

export class EhrEquipmentRecord {
  public selected: boolean;

  public id: string = '';
  public meId: string = '';
  public manufacturer: string = '';
  public siteDoDDAC: string = '';
  public mtfOrgID: string = '';
  public meEcriProductId: string = '';
  public deviceText: string = '';
  public deleteInd: string = '';
  public meManufModelId: string = '';
  public meMfgSerialId: string = '';
  public itemSerial: string = '';
  public enterpriseProductIdentifier: string = '';
  public ehrPreviousEnterpriseProductIdentifier: string = '';
  public itemId: string = '';
  public meEcnId: string = '';
  public isEhrEnabled: boolean = false;
  public meGuid: string = '';
  public equipAccountingStatusCd: string = '';
  public ehrAvailableForService: boolean = false;
  public product: EhrProduct[] = [];

  // PT Display fields
  public ehrEnabledString: string = '';
  public manufacturerCatalogNumber: string = '';
  public shortItemDescription: string = '';
  public longItemDescription: string = '';
  public nameplateModel: string = '';
  public commonModel: string = '';
}
