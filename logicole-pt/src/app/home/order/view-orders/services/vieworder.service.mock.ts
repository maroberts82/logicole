import {of} from 'rxjs';
import {OrderRef} from '../../models/order-ref.model';
import {tap} from 'rxjs/operators';
import {OrderDTO} from '../models/order-dto.model';

export class VieworderServiceMock {
  public selectedOrder: OrderDTO = new OrderDTO();
  constructor() {
  }

  public getOrderDetails(order: OrderDTO) {
    return of(new OrderDTO());
  }

  public getOrderDetailsFromOrderRef(orderRef: OrderRef) {
    return of(new OrderDTO());
  }

  public getTotalOrderCost(order){
    return 0;
  }
}
