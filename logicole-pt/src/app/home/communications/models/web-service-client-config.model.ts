export class WebServiceClientConfig {
  public webServiceClientName: string = '';
  public webServiceHostUrl: string = '';
  public isEnabled: boolean;
  public numRetries: number;
  public connectionTimeoutOpenSeconds: number;
  public connectionTimeoutSendSeconds: number;
  public connectionTimeoutReceiveSeconds: number;
  public connectionTimeoutCloseSeconds: number;
  public lastUpdatedDate: Date;
  public lastUpdatedBy: string = '';
}
