import {FacilityRef} from '../../real-property/models/facility-ref.model';
import {SiteRef} from '../../real-property/models/site-ref.model';
import {InstallationRef} from '../../../models/installation-ref.model';
import {OrganizationRef} from '@lc-app-models';
import {CmmsErrorTypeRef} from './cmms-error-type-ref.model';

export class CmmsError {
  public id: string;
  public actionDate: Date;
  public eCmmsActionType: string;
  public workOrderId: string;
  public workOrderNumber: string;
  public externalWorkOrderId: string;
  public cmmsErrorTypeRef: CmmsErrorTypeRef;
  public facilityRef: FacilityRef;
  public siteRef: SiteRef;
  public installationRef: InstallationRef;
  public managedByOrganizationRef: OrganizationRef;

  // PT only
  public isMarkedForDelete: boolean;
  public facility: string;

  constructor(obj?: any) {
    this.id = obj && obj.id;
    this.actionDate = obj && obj.actionDate;
    this.eCmmsActionType = obj && obj.eCmmsActionType;
    this.workOrderId = obj && obj.workOrderId;
    this.workOrderNumber = obj && obj.workOrderNumber;
    this.externalWorkOrderId = obj && obj.externalWorkOrderId;
    this.cmmsErrorTypeRef = obj && obj.cmmsErrorTypeRef;
    this.facilityRef = obj && obj.facilityRef;
    this.siteRef = obj && obj.siteRef;
    this.installationRef = obj && obj.installationRef;
    this.managedByOrganizationRef = obj && obj.managedByOrganizationRef;
  }
}
