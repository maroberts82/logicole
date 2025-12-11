import {AssetRef} from '../../asset-management/models/asset-ref.model';

export class LicenseRegistry {
  public keyValue: string;
  public assetRef: AssetRef;

  // PT
  public ecn: string;
  public searchSuccess: string = null;
  public searchFailed: string = null;
  public searching: boolean = false;
}
