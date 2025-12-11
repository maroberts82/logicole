import {LaborRateFactorRef} from './labor-rate-factor-ref.model';

export class LaborCost {
  public hours: number;
  public cost: number;
  public laborRateFactorRef: LaborRateFactorRef = new LaborRateFactorRef();
  public isMarkedForEdit: boolean;
  public isMarkedForDelete: boolean;
}
