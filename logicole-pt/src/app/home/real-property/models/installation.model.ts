import {OperationalStatusRef} from './operational-status-ref.model';
import {ReportingComponentRef} from './reporting-component-ref.model';
import {OrganizationRef} from '@lc-app-models';
import {Metadata} from '../../../models/metadata.model';

export class Installation {
  public id: string = '';
  public name: string = '';
  public code: string = '';

  public serviceAgencyCode: string = '';
  public operationalStatusRef: OperationalStatusRef;
  public operationalStatusFormatted: string = '';
  public reportingComponentRef: ReportingComponentRef;
  public isRecordActive: boolean = false;
  public isRecordActiveFormatted: string = '';
  public createdDate: Date;
  public createdDateFormatted: string = '';
  public closedDate: Date;
  public _metadata: Metadata;
  public isVirtualInstallation: boolean = false;
  public isDhaInstallation: boolean = false;
  public siteDodaac: string[] = [];
  public managedByNodeRef: OrganizationRef[] = [];

  // Notes
  // public notes: Array<any> = [];

  // PT only
  public selected: boolean = false;
  public managedByNodeNames: string = '';

  constructor(obj?: Installation) {
    this.id = obj && obj.id || '';
    this.name = obj && obj.name;
    this.code = obj && obj.code;
    this.serviceAgencyCode = obj && obj.serviceAgencyCode;
    this.operationalStatusRef = obj && obj.operationalStatusRef || this.emptyOperationalStatusRef();
    this.reportingComponentRef = obj && obj.reportingComponentRef || this.emptyReportingComponentRef();
    this.isRecordActive = obj && obj.isRecordActive;
    this.createdDate = obj && obj.createdDate;
    this._metadata = obj && obj._metadata || new Metadata();
    this.closedDate = obj && obj.closedDate;
    this.isVirtualInstallation = obj && obj.isVirtualInstallation;
    this.isDhaInstallation = obj && obj.isDhaInstallation;
    this.siteDodaac = obj && obj.siteDodaac || [];
    this.managedByNodeRef = obj && obj.managedByNodeRef || [];
  }

  private emptyOperationalStatusRef() {
    const operationalStatusRef: OperationalStatusRef = new OperationalStatusRef();
    operationalStatusRef.id = '';
    operationalStatusRef.code = '';
    operationalStatusRef.definition = '';
    operationalStatusRef.hashValue = 0;
    return operationalStatusRef;
  }
  private emptyReportingComponentRef() {
    const reportingComponentRef: ReportingComponentRef = new ReportingComponentRef();
    reportingComponentRef.id = '';
    reportingComponentRef.code = '';
    reportingComponentRef.description = '';
    return reportingComponentRef;
  }
  private emptyOrganizationRef() {
    const organizationRef: OrganizationRef = new OrganizationRef();
    organizationRef.id = '';
    organizationRef.name = '';
    organizationRef.organizationIdentifier = '';
    organizationRef.hashValue = 0;
    return organizationRef;
  }
}
