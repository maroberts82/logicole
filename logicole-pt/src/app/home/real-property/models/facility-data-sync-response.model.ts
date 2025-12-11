
export class FacilityDataSyncResponse {
  public dodaac: string = '';
  public receivedDate: string = '';
  public responseStatus: string = '';
  public message: string = '';
  public imageDataId: string = '';
  public translationProcessCodeId: string = '';
  public transmitProcessCodeId: string = '';
  public requestId: string = '';
  public type: string = '';
  public action: string = '';

  constructor(obj?: FacilityDataSyncResponse) {
    this.dodaac = obj && obj.dodaac || '';
    this.receivedDate = obj && obj.receivedDate || '';
    this.responseStatus = obj && obj.responseStatus || '';
    this.message = obj && obj.message || '';
    this.imageDataId = obj && obj.imageDataId || '';
    this.translationProcessCodeId = obj && obj.translationProcessCodeId || '';
    this.transmitProcessCodeId = obj && obj.transmitProcessCodeId || '';
    this.requestId = obj && obj.requestId || '';
    this.type = obj && obj.type || '';
    this.action = obj && obj.action || '';
  }
}
