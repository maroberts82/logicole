export class OutboundConfigSettings {
  public httpRetries: number;
  public connectionTimeoutSeconds: number;
  public callMaximumTimeoutSeconds: number;
  public readTimeoutSeconds: number;
  public writeTimeoutSeconds: number;
  public cachedDmlssAuthTokenExpirationOffset: number;
  public externalCommsInd: boolean;
  public useCachedAuthTokens: boolean;
  public maximoUrl: string;
  public maximoEnabled: boolean;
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
