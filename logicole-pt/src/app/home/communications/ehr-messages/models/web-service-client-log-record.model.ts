export class WebServiceClientLogRecord {
  public id: string = '';
  public actionDate: Date;
  public webServiceUrl: string = '';
  public destinationSiteOrgId: string = '';
  public requestHeaders: string = '';
  public requestBody: string = '';
  public responseHeaders: string = '';
  public responseBody: string = '';
  public responseCode: number = 0;
  public reasonPhrase: string = '';
  public protocolVersion: string = '';
  public errorMessage: string = '';

  // PT Display Fields
  public actionDateFormatted: string = '';
  public requestBodyTruncated: string = '';
  public responseBodyTruncated: string = '';
}
