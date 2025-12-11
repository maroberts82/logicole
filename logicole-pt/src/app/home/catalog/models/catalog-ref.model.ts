import {PackagingDetail} from '../../jmlfdc-admin/abi-management/models/packaging-detail.model';

export class CatalogRef {

  public id: string = '';
  public enterpriseProductIdentifier: string;
  public sellerPackageQuantity: number;
  public sellerPackageUnit: string;
  public price: number;
  public catalogItemIdentifier: string;
  public sellerPackageUnitText: string;
  public itemPackaging: PackagingDetail;

  constructor(obj?: any) {
    this.id = obj && obj.id || '';
    this.enterpriseProductIdentifier = obj && obj.enterpriseProductIdentifier || '';
    this.sellerPackageQuantity = obj && obj.packageQuantity || '';
    this.sellerPackageUnit = obj && obj.packageUnit || '';
    this.price = obj && obj.price || '';
    this.catalogItemIdentifier = obj && obj.catalogItemIdentifier || '';
    this.sellerPackageUnitText = obj && obj.packageUnitDescription || '';
    this.itemPackaging = obj && obj.itemPackaging || null;
  }
}
