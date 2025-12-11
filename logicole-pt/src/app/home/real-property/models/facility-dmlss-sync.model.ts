import {FacilityDataSyncResponse} from './facility-data-sync-response.model';

export class FacilityDmlssSync {
  public id: string = '';
  public siteName: string = '';
  public siteDodaac: string = '';
  public installationName: string = '';
  public name: string = '';
  public facilityNumber: string = '';
  public facilityType: string = '';
  public commandClaimantCode: string = '';
  public isFacilityActive: boolean = false;
  public lastDataSyncResponse: FacilityDataSyncResponse;

  constructor(obj?: FacilityDmlssSync) {
    this.id = obj && obj.id || '';
    this.siteName = obj && obj.siteName || '';
    this.siteDodaac = obj && obj.siteDodaac || '';
    this.installationName = obj && obj.installationName || '';
    this.name = obj && obj.name || '';
    this.facilityNumber = obj && obj.facilityNumber || '';
    this.facilityType = obj && obj.facilityType || '';
    this.commandClaimantCode = obj && obj.commandClaimantCode || '';
    this.isFacilityActive = obj && obj.isFacilityActive || false;
    this.lastDataSyncResponse = obj && obj.lastDataSyncResponse || new FacilityDataSyncResponse();
  }
}
