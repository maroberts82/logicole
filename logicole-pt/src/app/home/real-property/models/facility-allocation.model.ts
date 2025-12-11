import {FacilityRef} from './facility-ref.model';
import {OrganizationCodeRef} from './organization-code-ref.model';
import {MainAccountCodeRef} from './main-account-code-ref.model';
import {ReimbursableAgreementSupportRef} from './reimbursable-agreement-support-ref.model';
import {DmisIdRef} from './dmis-id-ref.model';

export class FacilityAllocation {
  public id: string = '';
  public facilityRef: FacilityRef;
  public userOrganizationRef: OrganizationCodeRef;
  public sustainmentFundRef: MainAccountCodeRef;
  public sustainmentOrgRef: OrganizationCodeRef;
  public operationalFundRef: MainAccountCodeRef;
  public operationalOrgRef: OrganizationCodeRef;
  public categoryCodeId: string = '';
  public sizeQty: number = 0;
  public sizeQtyUomCode: string = '';
  public sharedUseType: string = '';
  public reimbursableAgreementSupportRef: ReimbursableAgreementSupportRef;
  public dmlssAllocSerial: number = 0;
  public dmisIdRef: DmisIdRef;

  constructor(obj?: FacilityAllocation) {
    this.id = obj && obj.id || '';
    if (obj && obj.facilityRef) {
      this.facilityRef = new FacilityRef(obj.facilityRef);
    } else {
      this.facilityRef = new FacilityRef();
    }
    if (obj && obj.userOrganizationRef) {
      this.userOrganizationRef = new OrganizationCodeRef(obj.userOrganizationRef);
    } else {
      this.userOrganizationRef = new OrganizationCodeRef();
    }
    if (obj && obj.sustainmentFundRef) {
      this.sustainmentFundRef = new MainAccountCodeRef(obj.sustainmentFundRef);
    } else {
      this.sustainmentFundRef = new MainAccountCodeRef();
    }
    if (obj && obj.sustainmentOrgRef) {
      this.sustainmentOrgRef = new OrganizationCodeRef(obj.sustainmentOrgRef);
    } else {
      this.sustainmentOrgRef = new OrganizationCodeRef();
    }
    if (obj && obj.operationalFundRef) {
      this.operationalFundRef = new MainAccountCodeRef(obj.operationalFundRef);
    } else {
      this.operationalFundRef = new MainAccountCodeRef();
    }
    if (obj && obj.operationalOrgRef) {
      this.operationalOrgRef = new OrganizationCodeRef(obj.operationalOrgRef);
    } else {
      this.operationalOrgRef = new OrganizationCodeRef();
    }
    this.categoryCodeId = obj && obj.categoryCodeId || '';
    this.sizeQty = obj && obj.sizeQty || 0;
    this.sizeQtyUomCode = obj && obj.sizeQtyUomCode || '';
    this.sharedUseType = obj && obj.sharedUseType || '';
    if (obj && obj.reimbursableAgreementSupportRef) {
      this.reimbursableAgreementSupportRef = new ReimbursableAgreementSupportRef(obj.reimbursableAgreementSupportRef);
    } else {
      this.reimbursableAgreementSupportRef = new ReimbursableAgreementSupportRef();
    }
    this.dmlssAllocSerial = obj && obj.dmlssAllocSerial || 0;

    if (obj && obj.dmisIdRef) {
      this.dmisIdRef = new DmisIdRef(obj.dmisIdRef);
    } else {
      this.dmisIdRef = new DmisIdRef();
    }

  }
}
