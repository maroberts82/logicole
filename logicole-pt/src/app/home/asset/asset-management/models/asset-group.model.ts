import {NomenclatureRef} from '../../classification/nomenclature/models/nomenclature-ref.model';
import {FacilityRef} from '../../../real-property/models/facility-ref.model';
import {SiteInstallation} from '../../../real-property/models/site-installation.model';
import {SiteRef} from '../../../real-property/models/site-ref.model';

export class AssetGroup {
  public id: string = '';
  public assetGroupName: string = '';
  public assetType: string = '';
  public facilityRef: FacilityRef = new FacilityRef();
  public installationRef: SiteInstallation = new SiteInstallation();
  public installationSiteRef: SiteRef = new SiteRef();
  public nomenclatureRef: NomenclatureRef = new NomenclatureRef();
  public qaInspectionMethod: string = '';
  public qcInspectionMethod: string = '';
  public riskFactor: string = '';
}
