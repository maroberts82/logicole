import {PickDetails} from './pick-details.model';
import {BuyerRef} from '../../order/models/buyer-ref.model';
import {Note} from '@lc-app-models';

export class PickList {
  public id: string;
  public assignedUser: string;
  public updatedBy: string;
  public updateDate: Date;
  public inventoryOwnerRef: any;
  public name: string;
  public number: string;
  public pickDetails: Array<PickDetails>;
  public sellerId: string;
  public status: string;
  public buyerRef: BuyerRef;
  public notes: Note[];
  public selected: boolean = false;

  // PT ONLY - needed for table wrapper to sort/filter the nested array buyerGroup's properties
  public locationNameForPtFilter: string;
  public itemIdForPtFilter: string;
  public itemDescForPtFilter: string;

  constructor(obj?: PickList) {
    this.id = obj && obj.id || '';
    this.assignedUser = obj && obj.assignedUser || '';
    this.updatedBy = obj && obj.updatedBy || '';
    this.updateDate = obj && obj.updateDate || null;
    this.inventoryOwnerRef = obj && obj.inventoryOwnerRef || null;
    this.name = obj && obj.name || '';
    this.number = obj && obj.number || '';
    this.pickDetails = obj && obj.pickDetails || [];
    this.sellerId = obj && obj.sellerId || '';
    this.status = obj && obj.status || '';
    this.buyerRef = obj && obj.buyerRef || null;

    this.locationNameForPtFilter = obj && obj.locationNameForPtFilter || '';
    this.itemIdForPtFilter = obj && obj.itemIdForPtFilter || '';
    this.itemDescForPtFilter = obj && obj.itemDescForPtFilter || '';



  }
}
