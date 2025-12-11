import {ProjectRef} from '../../../../real-property/project/models/project-ref.model';
import {RealPropertyProjectFund} from '../../../../real-property/models/real-property-project-fund.model';
import {FacilityRef} from '../../../../real-property/models/facility-ref.model';
import {ProjectMilestone} from '../../../../real-property/project/models/project-milestone.model';
import {SiteRef} from '../../../../real-property/models/site-ref.model';

export class RPProjectBusinessEvent {
  public action: string;
  public realPropertyProjectRef: ProjectRef;
  public realPropertyProjectFund: RealPropertyProjectFund;
  public transactionalAmount: number;
  public projectSiteRef: SiteRef;
  public projectWorkFiscalYear: string;
  public projectFacilityRefList: FacilityRef[] = [];
  public projectMilestoneList: ProjectMilestone[] = [];
  public projectWorkflowStepName: String;

  constructor(obj?: any) {
    this.action = obj?.action || '';
    this.projectWorkFiscalYear = obj?.projectWorkFiscalYear || '';
    this.projectWorkflowStepName = obj?.projectWorkflowStepName || '';
    this.realPropertyProjectRef = obj?.realPropertyProjectRef ? new ProjectRef(obj.realPropertyProjectRef) : null;
    this.realPropertyProjectFund = obj?.realPropertyProjectFund ? new RealPropertyProjectFund(obj.realPropertyProjectFund) : null;
    this.transactionalAmount = obj?.transactionalAmount || 0;
    this.projectSiteRef = obj?.projectSiteRef ? new SiteRef(obj.projectSiteRef) : null;
    this.projectFacilityRefList = obj?.projectFacilityRefList?.map(ref => new FacilityRef(ref)) || [];
    this.projectMilestoneList = obj?.projectMilestoneList?.map(milestone => new ProjectMilestone(milestone)) || [];
  }
}
