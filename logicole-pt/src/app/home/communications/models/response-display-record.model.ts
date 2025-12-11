import {IdData} from '../../../models/id-data.model';

export class ResponseDisplayRecord extends IdData{
  public beforeImage: string = '';
  public afterImage: string = '';
  public processDate: Date;
  public type: string = '';
  public subtype: string = '';
  public httpResponse: string = '';
  public httpResponseHeaders: string = '';
  public owningNodeName: string = '';
  public owningNodeIdentifier: string = '';
  public contractNumber: string = '';
  public callNumber: string = '';
  public sourceOfSupplyCode: string = '';
  public transformationStatus: string = '';
  public transformationStatusDetails: string = '';
  public transmissionStatus: string = '';
  public transmissionStatusDetails: string = '';
  public transmitFilename: string = '';
  public userId: string = '';
  public responseUuid: string = '';
  public direction: string = '';
  public dismissibleErrorIndicator: boolean = false;
  public dismissErrorDate: Date;
  public dismissErrorIndicator: boolean = false;
  public dismissErrorUserId: string = '';
  public responseAuditId: string = '';
}
