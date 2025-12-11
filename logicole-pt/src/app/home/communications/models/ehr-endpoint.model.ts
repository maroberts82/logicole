import {WebServiceClientConfig} from './web-service-client-config.model';

export class EhrEndpoint {
  public id: string = '';
  public name: string = '';
  public description: string = '';
  public distinguishedName: string = '';
  public isEnabled: boolean;
  public orderLineCommentIsEnabled: boolean;
  public poAckWebServiceClient: WebServiceClientConfig = new WebServiceClientConfig();
  public changeNoticeWebServiceClient: WebServiceClientConfig = new WebServiceClientConfig();
  public shipNoticeWebServiceClient: WebServiceClientConfig = new WebServiceClientConfig();
}
