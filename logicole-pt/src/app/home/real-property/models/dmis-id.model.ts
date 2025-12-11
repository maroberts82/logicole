import {OrganizationRef} from '@lc-app-models';

export class DmisId {
  public id: string;
  public dmisId: string;
  public facilityTypeCode: string;
  public facilityName: string;
  public dmisParentId: string;
  public authorizedTricareEnrollSiteInd: string;
  public dhpCodeInd: string;
  public managedByNodeRef: OrganizationRef;

  public hashValue: number;

  constructor(obj?: DmisId) {
    this.id = obj && obj.id || null;
    this.dmisId = obj && obj.dmisId || null;
    this.facilityTypeCode = obj && obj.facilityTypeCode || null;
    this.facilityName = obj && obj.facilityName || null;
    this.dmisParentId = obj && obj.dmisParentId || null;
    this.authorizedTricareEnrollSiteInd = obj && obj.authorizedTricareEnrollSiteInd || '';
    this.dhpCodeInd = obj && obj.dhpCodeInd || '';
    this.managedByNodeRef = obj && obj.managedByNodeRef || new OrganizationRef();
    this.hashValue = obj && obj.hashValue || 0;
  }
}
