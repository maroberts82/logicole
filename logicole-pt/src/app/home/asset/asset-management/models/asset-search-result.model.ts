import {OrganizationRef} from '@lc-app-models';
import {NomenclatureRef} from '../../classification/nomenclature/models/nomenclature-ref.model';
import {AssetLocationInformation} from './asset-location-information.model';
import {AssetGroupRef} from './asset-group-ref.model';
import {Features} from './features.model';

export class AssetSearchResult {
  public id: string;
  public identifier: string;
  public assetGroupRef: AssetGroupRef;
  public assetType: string;
  public isActive: boolean;
  public nomenclatureRef: NomenclatureRef;
  public locationInformation: AssetLocationInformation;
  public managedByNodeRef: OrganizationRef;
  public features: Features;

  // PT only
  public selected: boolean;
  public nomenclatureFormatted: string = '';
  public isEquipmentActiveFormatted: string = '';
}
