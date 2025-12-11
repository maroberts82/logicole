import {ProjectChangeOrderFunding} from './project-change-order-funding.model';

export class ProjectChangeOrder {
  public id: string = '';
  public changeOrderNumber: string = '';
  public changeOrderDescription: string = '';
  public changeOrderFundingList: ProjectChangeOrderFunding[] = [];

  // PT only
  public isMarkedForDelete: boolean = false;
  public isNewRecord: boolean = false;

  constructor(obj?: ProjectChangeOrder) {
    this.id = obj && obj.id || '';
    this.changeOrderNumber = obj && obj.changeOrderNumber || '';
    this.changeOrderDescription = obj && obj.changeOrderDescription || '';
    if (obj && obj.changeOrderFundingList) {
      this.changeOrderFundingList = [];
      for (let i = 0; i < obj.changeOrderFundingList.length; i++) {
        this.changeOrderFundingList.push(new ProjectChangeOrderFunding(obj.changeOrderFundingList[i]));
      }
    } else {
      this.changeOrderFundingList = [];
    }
  }
}
