import {Observable, of} from 'rxjs';
import {PutAway} from '../../models/put-away.model';

export class PutAwayServiceMock {
  public getPutAwayRequestbyInventoryOwner(inventoryOwnerId: string): Observable<PutAway> {
    return of();
  }
}
