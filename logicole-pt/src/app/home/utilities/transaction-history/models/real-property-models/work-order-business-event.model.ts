import {WorkOrderRef} from '../../../../work-orders/models/work-order-ref.model';
import {ClassificationTypeRef} from '../../../../work-orders/models/classification-type-ref.model';
import {SiteRef} from '../../../../real-property/models/site-ref.model';
import {FacilityRef} from '../../../../real-property/models/facility-ref.model';
import {RealPropertyFunding} from '../../../../real-property/models/real-property-funding.model';

export class WorkOrderBusinessEvent {
  public action: string;
  public workOrderRef: WorkOrderRef;
  public realPropertyProjectFund: RealPropertyFunding;
  public transactionalAmount: number;
  public fundType: string;
  public woFundingFiscalYear: string;
  public woSubject: string;
  public woLegacyNumber: string;
  public woSiteRef: SiteRef;
  public woFacilityRef: FacilityRef;
  public woClassificationTypeRef: ClassificationTypeRef;
  public woRequestDate: Date;
  public woWorkflowStepName: string;

  constructor(obj?: any) {
    this.action = obj?.action || '';
    this.workOrderRef = obj?.workOrderRef ? new WorkOrderRef(obj.workOrderRef) : null;
    this.realPropertyProjectFund = obj?.realPropertyProjectFund ? new RealPropertyFunding(obj.realPropertyProjectFund) : null;
    this.transactionalAmount = obj?.transactionalAmount || 0;
    this.fundType = obj?.fundType || '';
    this.woFundingFiscalYear = obj?.woFundingFiscalYear || '';
    this.woSubject = obj?.woSubject || '';
    this.woLegacyNumber = obj?.woLegacyNumber || '';
    this.woWorkflowStepName = obj?.woWorkflowStepName || '';
    this.woRequestDate = obj?.woRequestDate || null;
    this.woSiteRef = obj?.woSiteRef ? new SiteRef(obj.woSiteRef) : null;
    this.woFacilityRef = obj?.woFacilityRef ? new FacilityRef(obj.woFacilityRef) : null;
    this.woClassificationTypeRef = obj?.woClassificationTypeRef ? new ClassificationTypeRef(obj.woClassificationTypeRef) : null;
  }
}



