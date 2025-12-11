import {InvReturn} from '../models/inv-return.model';
import {InventorySystem} from '../../models/inv-system.model';

export class InvReturnServiceMock {

  public invReturns: InvReturn[] = [];

  public selectedReturn: InvReturn = new InvReturn();
  private currentInventoryOwner: InventorySystem = new InventorySystem();

  public getSelectedReturn(): InvReturn {
    return this.selectedReturn;
  }

  public setSelectedReturn(value: InvReturn) {
    this.selectedReturn = value;
  }

  public getCurrentInventoryOwner(): InventorySystem {
    return this.currentInventoryOwner;
  }

  public setCurrentInventoryOwner(inventoryOwner: InventorySystem): void {
    this.currentInventoryOwner = inventoryOwner;
  }

  public getDestructionMethods() {
  }

  public getReturnTypes() {
  }

  public refreshReturns() {
      this.invReturns = new Array<InvReturn>();

  }

  public saveReturnInfo() {
      this.refreshReturns();
  }

  public saveReturnPickupInfo() {
      this.refreshReturns();
  }

  public saveReturnDispositionInfo() {
      this.refreshReturns();
     }

  public cancelReturn() {
      this.refreshReturns();
  }

  public completeReturn() {
      this.refreshReturns();
  }


}
