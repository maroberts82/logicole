import {RequirementPriority} from './requirement-priority.model';
import {SiteRef} from '../../models/site-ref.model';
import {FacilityRef} from '../../models/facility-ref.model';

export class RequirementPrioritization {
  public id: string;
  public requirementNumber: string;
  public title: string;
  public estimateDesignAmt: number;
  public estimateWorkAmt: number;
  public programFiscalYear: string;
  public priorityList: RequirementPriority[];
  public siteRef: SiteRef;
  public facilityRef: FacilityRef;

  // for use in PT
  public prioritySite: number = 0;
  public priorityRegion: number = 0;
  public priorityService: number = 0;
  public priorityAgency: number = 0;
  public priorityToEdit: number = 0;

  public estimateTotal: number = null;

  public selected: boolean = false;

  constructor(obj?: RequirementPrioritization) {
    this.id = obj && obj.id || '';
    this.requirementNumber = obj && obj.requirementNumber || '';
    this.title = obj && obj.title || '';
    this.programFiscalYear = obj && obj.programFiscalYear || '';

    this.estimateDesignAmt = obj && obj.estimateDesignAmt || null;
    this.estimateWorkAmt = obj && obj.estimateWorkAmt || null;

    if (this.estimateDesignAmt != null || this.estimateWorkAmt != null) {
      this.estimateTotal = (this.estimateDesignAmt || 0) + (this.estimateWorkAmt || 0);
    }

    if (obj && obj.priorityList) {
      this.priorityList = [];
      for (let i = 0; i < obj.priorityList.length; i++) {
        const priority: RequirementPriority = new RequirementPriority(obj.priorityList[i]);
        this.priorityList.push(priority);
        switch (priority.nodeTypeRef.level) {
          case 100: this.priorityAgency = priority.priority; break;
          case 200: this.priorityService = priority.priority; break;
          case 300: this.priorityRegion = priority.priority; break;
          case 400: this.prioritySite = priority.priority; break;
        }
      }
    } else {
      this.priorityList = [];
    }

    if (obj && obj.siteRef) {
      this.siteRef = new SiteRef(obj.siteRef);
    } else {
      this.siteRef = new SiteRef();
    }

    if (obj && obj.facilityRef) {
      this.facilityRef = new FacilityRef(obj.facilityRef);
    } else {
      this.facilityRef = new FacilityRef();
    }
  }
}
