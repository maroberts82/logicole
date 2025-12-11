import {RealPropertyFunding} from '../../real-property/models/real-property-funding.model';

export class CostSummary {
  public createdDate: Date;
  public labor: number;
  public laborFunding: RealPropertyFunding;
  public parts: number;
  public partsFunding: RealPropertyFunding;
  public material: number;
  public materialFunding: RealPropertyFunding;
  public total: number;

  constructor(obj?: any) {
    this.createdDate = obj && obj.createdDate || new Date(); // TODO remove new date if null logic
    this.labor = obj && obj.labor || 0;
    this.laborFunding = obj && obj.laborFunding ? new RealPropertyFunding(obj.laborFunding) : null;
    this.parts = obj && obj.parts || 0;
    this.partsFunding = obj && obj.partsFunding ? new RealPropertyFunding(obj.partsFunding) : null;
    this.material = obj && obj.material || 0;
    this.materialFunding = obj && obj.materialFunding ? new RealPropertyFunding(obj.materialFunding) : null;
    this.total = obj && obj.total || 0;
  }
}
