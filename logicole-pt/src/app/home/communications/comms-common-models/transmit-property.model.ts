export class TransmitProperty {
  public id: any;
  public connectionTimeoutSeconds: number;
  public callMaximumTimeoutSeconds: number;
  public readTimeoutSeconds: number;
  public writeTimeoutSeconds: number;
  public cachedDmlssAuthTokenExpirationOffset: number;
  public httpRetries: number;
  public externalCommsInd: boolean;
  public transportLayerSecurityProtocol: string;
  public maximoUrl: string;
  public maximoEnabled: boolean;
  public dmlssAuthTokenUrlPattern: string;
  public dmlssAuthTokenRequestBody: string;
  public dmlssAuthTokenHeaders: [
    {
      name: string;
      value: string;
    }
    ];
  public dmlssRestApiHeaders: [
    {
      name: string;
      value: string;
    }
    ];
  public dmlssEhrPlaceOrderApiHeaders: [
    {
      name: string;
      value: string;
    }
    ];
  public genesisEhrSendStatusApiHeaders: [
    {
      name: string;
      value: string;
    }
    ];
  public dmlssDbUrlPattern: string;
  public dmlssEhrPlaceOrderApiUrlPattern: string;
  public useCachedAuthTokens: boolean;
  public daasProperties: {
    interfaceEnabled: boolean,
    primaryIp: string,
    secondaryIp: string,
    urlPattern: string,
    x12TestIndicator: boolean
  };
  public ssoSapTewlsHttpRetries: number;
  public ssoSapTewlsUrl: string;
}
