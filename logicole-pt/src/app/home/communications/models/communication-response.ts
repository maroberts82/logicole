import {OrganizationRef} from '@lc-app-models';

export class CommunicationResponse {

  public relatedTransactionId: string;
  public responseType: string;
  public responseSubtype: string;
  public requestUuid: string;
  public submitDate: Date;
  public transformationStatus: string;
  public transformationStatusDetails: string;
  public transmissionStatus: string;
  public transmissionStatusDetails: string;
  public imageDataId: string;
  public owningOrgRef: OrganizationRef;
  public transmitFilename: string;
  public httpResponse: string;
  public httpResponseHeaders: string;
  public userId: string;

}
