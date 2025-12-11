import {FacilityRef} from '../../models/facility-ref.model';
import {SiteRef} from '../../models/site-ref.model';
import {FacilityTypeRef} from '../../models/facility-type-ref.model';
import {OrganizationRef} from '@lc-app-models';

export class RequirementHeader {
  public id: string;
  public requirementNumber: string;
  public dmlssRequirementNumber: string;
  public title: string;
  public facilityRef: FacilityRef;
  public siteRef: SiteRef;
  public interimFacilityNumber: string;
  public facilityTypeRef: FacilityTypeRef;
  public clearAssets: boolean;
  public isPackageInd: boolean;
  public managedByNodeRef: OrganizationRef;

  constructor(obj?: RequirementHeader) {
    this.id = obj && obj.id || '';
    this.requirementNumber = obj && obj.requirementNumber || '';
    this.dmlssRequirementNumber = obj && obj.dmlssRequirementNumber || '';
    this.title = obj && obj.title || '';
    this.facilityRef = obj && obj.facilityRef || null;
    this.siteRef = obj && obj.siteRef || null;
    this.interimFacilityNumber = obj && obj.interimFacilityNumber || '';
    this.facilityTypeRef = obj && obj.facilityTypeRef || null;
    this.clearAssets = obj && obj.clearAssets || false;
    this.isPackageInd = obj && obj.isPackageInd || false;
    this.managedByNodeRef = obj && obj.managedByNodeRef || null;
  }
}
