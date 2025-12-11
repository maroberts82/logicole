import {SiteInstallation} from './site-installation.model';
import {LandArea} from './land-area.model';
import {SiteAddress} from './site-address.model';
import {AddressCity} from './address-city.model';
import {AddressCountry} from './address-country.model';
import {AddressCounty} from './address-county.model';
import {AddressState} from './address-state.model';
import {OperationalStatusRef} from './operational-status-ref.model';
import {ReportingComponentRef} from './reporting-component-ref.model';
import {CommandClaimantRef} from './command-claimant-ref.model';
import {MetroStatisticalAreaRef} from './metro-statistical-area-ref.model';
import {EpaRegionRef} from './epa-region-ref.model';
import {GsaRegionRef} from './gsa-region-ref.model';
import {GeoLocation} from './geo-location.model';
import {OrganizationRef} from '@lc-app-models';

export class Site {
  public id: string = '';
  public name: string = '';
  public code: string = '';
  public rpsuid: string = '';
  public serviceAgencyCode: string = '';
  public ruralUrbanCode: string = '';
  public congressionalDistrictCode: string = '';
  public geoLocation: GeoLocation;
  public operationalStatusRef: OperationalStatusRef;
  public operationalStatusFormatted: string = '';
  public reportingComponentRef: ReportingComponentRef;
  public commandClaimantRef: CommandClaimantRef;
  public installationRef: SiteInstallation;
  public metroStatisticalAreaRef: MetroStatisticalAreaRef;
  public landArea: LandArea;
  public epaRegionRef: EpaRegionRef;
  public gsaRegionRef: GsaRegionRef;
  public address: SiteAddress;
  public isPrimary: boolean = false;
  public isRecordActive: boolean = false;
  public isRecordActiveFormatted: string = '';
  public isLeased: boolean = false;
  public createdDate: Date;
  public createdDateFormatted: string = '';
  public closedDate: Date;
  public releaseDate: Date;
  public siteDodaac: string[] = [];
  public managedByNodeRef: OrganizationRef[] = [];


  // PT only
  public selected: boolean = false;
  public managedByNodeNames: string = '';
  public displayName: string = '';

  constructor(obj?: Site) {
    this.id = obj && obj.id || '';
    this.name = obj && obj.name || '';
    this.code = obj && obj.code || '';
    this.rpsuid = obj && obj.rpsuid || '';
    this.serviceAgencyCode = obj && obj.serviceAgencyCode || '';
    this.ruralUrbanCode = obj && obj.ruralUrbanCode || '';
    this.congressionalDistrictCode = obj && obj.congressionalDistrictCode || '';
    this.geoLocation = (obj && obj.geoLocation ? new GeoLocation(obj.geoLocation) : this.emptyGeoLocation());
    this.operationalStatusRef = obj && obj.operationalStatusRef || this.emptyOperationalStatusRef();
    this.reportingComponentRef = obj && obj.reportingComponentRef || this.emptyReportingComponentRef();
    this.commandClaimantRef = obj && obj.commandClaimantRef || this.emptyCommandClaimantRef();
    this.installationRef = obj && obj.installationRef;
    this.metroStatisticalAreaRef = obj && obj.metroStatisticalAreaRef || this.emptyMetroStatisticalAreaRef();
    this.landArea = (obj && obj.landArea ? new LandArea(obj.landArea) : this.emptyLandArea());
    this.epaRegionRef = obj && obj.epaRegionRef || this.emptyEpaRegionRef();
    this.gsaRegionRef = obj && obj.gsaRegionRef || this.emptyGsaRegionRef();
    this.address = (obj && obj.address ? new SiteAddress(obj.address) : this.emptyAddress());
    this.isPrimary = obj && obj.isPrimary;
    this.isRecordActive = obj && obj.isRecordActive;
    this.isLeased = obj && obj.isLeased;
    this.createdDate = obj && obj.createdDate;
    this.closedDate = obj && obj.closedDate;
    this.releaseDate = obj && obj.releaseDate;
    this.siteDodaac = obj && obj.siteDodaac || [];
    this.managedByNodeRef = obj && obj.managedByNodeRef || [];

    this.selected = obj?.selected || false;
    this.managedByNodeNames = obj?.managedByNodeNames || '';
    this.displayName = obj?.displayName || '';
  }


  private emptyOperationalStatusRef() {
    const operationalStatusRef: OperationalStatusRef = new OperationalStatusRef();
    operationalStatusRef.id = '';
    operationalStatusRef.code = '';
    operationalStatusRef.definition = '';
    operationalStatusRef.hashValue = 0;
    return operationalStatusRef;
  }
  private emptyReportingComponentRef() {
    const reportingComponentRef: ReportingComponentRef = new ReportingComponentRef();
    reportingComponentRef.id = '';
    reportingComponentRef.code = '';
    reportingComponentRef.description = '';
    return reportingComponentRef;
  }
  private emptyCommandClaimantRef() {
    const commandClaimantRef: CommandClaimantRef = new CommandClaimantRef();
    commandClaimantRef.id = '';
    commandClaimantRef.code = '';
    commandClaimantRef.description = '';
    commandClaimantRef.hashValue = 0;
    return commandClaimantRef;
  }
  private emptyEpaRegionRef() {
    const epaRegionRef: EpaRegionRef = new EpaRegionRef();
    epaRegionRef.id = '';
    epaRegionRef.code = '';
    epaRegionRef.description = '';
    epaRegionRef.hashValue = 0;
    return epaRegionRef;
  }
  private emptyGsaRegionRef() {
    const gsaRegionRef: GsaRegionRef = new GsaRegionRef();
    gsaRegionRef.id = '';
    gsaRegionRef.code = '';
    gsaRegionRef.description = '';
    gsaRegionRef.hashValue = 0;
    return gsaRegionRef;
  }
  private emptyMetroStatisticalAreaRef() {
    const metroStatisticalAreaRef: MetroStatisticalAreaRef = new MetroStatisticalAreaRef();
    metroStatisticalAreaRef.id = '';
    metroStatisticalAreaRef.code = '';
    metroStatisticalAreaRef.description = '';
    metroStatisticalAreaRef.hashValue = 0;
    return metroStatisticalAreaRef;
  }
  private emptyLandArea() {
    const landArea: LandArea = new LandArea();
    landArea.uomCode = '';
    landArea.value = 0;
    return landArea;
  }
  private emptyAddress() {
    const address: SiteAddress = new SiteAddress();
    address.addresseeTitleName = '';
    address.directionCode = '';
    address.locationDirections = '';
    address.postalCode = '';
    address.primarySubdivisionCode = '';
    address.streetName = '';
    address.streetNumber = '';
    address.streetTypeCode = '';
    address.addressTypeCode = '';
    address.unitNumber = '';
    address.city = new AddressCity();
    address.country = new AddressCountry();
    address.county = new AddressCounty();
    address.state = new AddressState();
    return address;
  }
  private emptyGeoLocation() {
    const geoLocation: GeoLocation = new GeoLocation();
    geoLocation.type = '';
    geoLocation.coordinates = [];
    geoLocation.coordinates.push('');
    geoLocation.coordinates.push('');
    return geoLocation;
  }
}
