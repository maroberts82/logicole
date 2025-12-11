import {NomenclatureRef} from '../../classification/nomenclature/models/nomenclature-ref.model';
import {FacilityRef} from '../../../real-property/models/facility-ref.model';
import {SiteRef} from '../../../real-property/models/site-ref.model';
import {SiteInstallation} from '../../../real-property/models/site-installation.model';

export class AssetGroupSearchResults {
  public id: string = '';
  public assetGroupName: string = '';
  public facilityRef: FacilityRef = new FacilityRef();
  public installationRef: SiteInstallation = new SiteInstallation();
  public installationSiteRef: SiteRef = new SiteRef();
  public nomenclatureRef: NomenclatureRef = new NomenclatureRef();
  public riskFactor: string = '';

  // PT only
  public selected: boolean;
}
