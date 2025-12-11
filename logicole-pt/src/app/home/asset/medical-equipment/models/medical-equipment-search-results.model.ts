import {NomenclatureRef} from '../../classification/nomenclature/models/nomenclature-ref.model';
import {OrganizationRef} from '@lc-app-models';
import {AssetProduct} from '../../asset-management/models/asset-product.model';
import {MedicalEquipmentAsset} from './medical-equipment-asset.model';

export class MedicalEquipmentSearchResults {
  public assetType: string;
  public assetProduct: AssetProduct;
  public id: string;
  public identifier: string;
  public isActive: boolean;
  public managedByNodeRef: OrganizationRef;
  public medicalEquipmentAsset: MedicalEquipmentAsset;
  public nomenclatureRef: NomenclatureRef;

  // PT only
  public selected: boolean;
  public nomenclatureFormatted: string = '';

}
