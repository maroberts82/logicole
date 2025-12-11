export class EhrSiteCustomer {
  public id: string = '';
  public siteOrgId: string = '';
  public siteName: string = '';
  public custOrgSerial: number;
  public customerOrgId: string = '';
  public customerName: string = '';
  public sosCd: string = '';
  public sendItemCatalogEnabledFlag: string = '';
  public sendEquipmentCatalogEnabledFlag: string = '';
  public lastDmlssSyncDate: Date;
  public ehrLastEquipmentSyncDate: Date;
  public ehrLastItemSyncDate: Date;

  // PT Display fields
  public dmlssHost: string = '';
  public dmlssIp: string = '';
  public endpointClient: string = '';
  public sendItemCatalogEnabled: boolean = false;
  public sendEquipmentCatalogEnabled: boolean = false;
  public lastDmlssSyncDateFormatted: string = '';
  public ehrLastEquipmentSyncDateFormatted: string = '';
  public ehrLastItemSyncDateFormatted: string = '';
}
