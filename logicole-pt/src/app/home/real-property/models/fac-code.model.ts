import { FacilityCategoryRef } from './facility-category-ref.model';

export class FacCode {
  public id: string;
  public code: string;
  public name: string;
  public isRetired: boolean;
  public facilityCategoryRef: FacilityCategoryRef;

  constructor(obj?: FacCode) {
    this.id = obj && obj.id || '';
    this.code = obj && obj.code || '';
    this.name = obj && obj.name || '';
    this.isRetired = obj && obj.isRetired || false;
    this.facilityCategoryRef = obj && obj.facilityCategoryRef || new FacilityCategoryRef();
  }
}
