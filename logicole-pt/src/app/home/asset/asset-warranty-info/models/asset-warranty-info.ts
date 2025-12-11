import {NomenclatureRef} from '../../classification/nomenclature/models/nomenclature-ref.model';
import {AssetAcquisitionInformation} from '../../asset-management/models/asset-acquisition-information.model';

export class AssetWarrantyInfo {
  public id: string;
  public identifier: string;
  public assetType: string;
  public nomenclatureRef: NomenclatureRef = new NomenclatureRef();
  public acquisitionInformation: AssetAcquisitionInformation = new AssetAcquisitionInformation();
}
