import {Business} from "./business.model";

export class MergeBusinessInfo {
  public primaryBusiness: Business
  public associatedIds: Array<string>;

  constructor(obj?: MergeBusinessInfo) {
    this.primaryBusiness = obj && obj.primaryBusiness;
    this.associatedIds = obj && obj.associatedIds || [];

  }
}
