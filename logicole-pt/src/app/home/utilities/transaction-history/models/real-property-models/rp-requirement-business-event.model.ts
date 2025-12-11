import {RequirementRef} from '../../../../real-property/requirements/models/requirement-ref.model';
import {RealPropertyProjectFund} from '../../../../real-property/models/real-property-project-fund.model';
import {SiteRef} from '../../../../real-property/models/site-ref.model';
import {RequirementTypeRef} from '../../../../real-property/requirements/models/requirement-type-ref.model';
import {FacilityRef} from '../../../../real-property/models/facility-ref.model';

export class RPRequirementBusinessEvent {
  public action: string;
  public requirementRef: RequirementRef;
  public realPropertyProjectFund: RealPropertyProjectFund;
  public transactionalAmount: number;
  public rqSiteRef: SiteRef;
  public rqProgramFiscalYear: String;
  public rqFacilityRef: FacilityRef;
  public rqTypeRef: RequirementTypeRef;
  public rqWorkflowStepName: String;
  constructor(obj?: any) {
    this.action = obj?.action || '';
    this.requirementRef = obj?.requirementRef ? new RequirementRef(obj.requirementRef) : null;
    this.realPropertyProjectFund = obj?.realPropertyProjectFund ? new RealPropertyProjectFund(obj.realPropertyProjectFund) : null;
    this.transactionalAmount = obj?.transactionalAmount || 0;
    this.rqProgramFiscalYear = obj?.rqProgramFiscalYear || '';
    this.rqWorkflowStepName = obj?.rqWorkflowStepName || '';
    this.rqFacilityRef = obj?.rqFacilityRef ? new FacilityRef(obj.rqFacilityRef) : null;
    this.rqSiteRef = obj?.rqSiteRef ? new SiteRef(obj.rqSiteRef) : null;
    this.rqTypeRef = obj?.rqTypeRef ? new RequirementTypeRef(obj.rqTypeRef) : null;
  }
}
