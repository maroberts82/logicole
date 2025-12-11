import {IdData} from '../../../../models/id-data.model';

export class HttpEndpointLogRecord extends IdData{
  public actionDate: Date;
  public requestUrl: string = '';
  public pkiDn: string = '';
  public requestSize: number = 0;
  public request: string = '';
  public responseSize: number = 0;
  public response: string = '';
  public httpResponseCode: number = 0;
  public errorMessage: string = '';

  // PT Display Fields
  public actionDateFormatted: string = '';
  public requestTruncated: string = '';
  public responseTruncated: string = '';
}
