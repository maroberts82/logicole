import {SiteRef} from '../../models/site-ref.model';
import {FacilityRef} from '../../models/facility-ref.model';
import {RequirementTypeRef} from './requirement-type-ref.model';


export class RequirementRequestAction {
  public id: string;
  public requirementNumber: string = '';
  public typeRef: RequirementTypeRef;
  public title: string = '';
  public siteRef: SiteRef;
  public facilityRef: FacilityRef;
  public requestDate: Date;
  public priority: string;
  public programFiscalYear: string;
  public currentStatus: string;
}
