import {Metadata} from '../../../models/metadata.model';

export class RpimInstallation {
  public installationCode: string;
  public installationName: string;
  public installationVirtualIndicator: string;
  public installationVirtualIndicatorFormatted: boolean;
  public installationCreationDate: string;
  public installationCloseDate: string;
  public installationOperationalStatusCode: string;
  public installationReportingComponentCode: string;
  public _metadata: Metadata;

  constructor(obj?: RpimInstallation) {
    this.installationCode = obj && obj.installationCode || '';
    this.installationName = obj && obj.installationName || '';
    this.installationVirtualIndicator = obj && obj.installationVirtualIndicator || '';
    this.installationVirtualIndicatorFormatted = (obj && obj.installationVirtualIndicator ? (obj.installationVirtualIndicator === 'Y' ? true : false) : false);
    this.installationCreationDate = obj && obj.installationCreationDate || '';
    this.installationCloseDate = obj && obj.installationCloseDate || '';
    this.installationOperationalStatusCode = obj && obj.installationOperationalStatusCode || '';
    this.installationReportingComponentCode = obj && obj.installationReportingComponentCode || '';
    this._metadata = obj && obj._metadata || new Metadata();
  }
}
