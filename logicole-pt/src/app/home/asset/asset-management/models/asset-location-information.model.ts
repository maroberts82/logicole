import {SpaceRef} from '../../../real-property/space/models/space-ref.model';
import {ZoneRef} from '../../../real-property/space/models/zone-ref.model';
import {FacilityRef} from '../../../real-property/models/facility-ref.model';
import {SiteRef} from '../../../real-property/models/site-ref.model';
import {SiteInstallation} from '../../../real-property/models/site-installation.model';
import {FloorRef} from '../../../real-property/space/models/floor-ref.model';

export class AssetLocationInformation {
  public location: string;
  public locationId: string;
  public otherLocation: string;
  public rfidTag: string;
  public rtlsLocation: string;
  public scannedBy: string;
  public subLocation: string;
  public temporaryLocation: string;

  public rtlsDate: Date;

  public facilityRef: FacilityRef;
  public floorRef: FloorRef;
  public installationRef: SiteInstallation;
  public installationSiteRef: SiteRef;
  public spaceRef: SpaceRef;
  public zoneRef: ZoneRef;

  constructor(obj?: any) {
    this.otherLocation = (obj && obj.hasOwnProperty('otherLocation')) ? obj.otherLocation : null;

    this.facilityRef = (obj && obj.hasOwnProperty('facilityRef')) ? obj.facilityRef : new FacilityRef();
    this.floorRef = (obj && obj.hasOwnProperty('facilityRef')) ? obj.floorRef : new FloorRef();
    this.installationRef = (obj && obj.hasOwnProperty('installationRef')) ? obj.installationRef : new SiteInstallation();
    this.installationSiteRef = (obj && obj.hasOwnProperty('installationSiteRef')) ? obj.installationSiteRef : new SiteRef();
    this.spaceRef = (obj && obj.hasOwnProperty('spaceRef')) ? obj.spaceRef : new SpaceRef();
    this.zoneRef = (obj && obj.hasOwnProperty('zoneRef')) ? obj.zoneRef : new ZoneRef();
  }
}

