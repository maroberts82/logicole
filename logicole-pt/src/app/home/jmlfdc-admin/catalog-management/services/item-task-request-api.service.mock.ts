import {Observable, of} from 'rxjs';
import {ItemTaskRequest} from '../models/item-task-request.model';

export class ItemTaskRequestApiServiceMock {

  constructor() {
  }

  public getAllItemTaskRequests(): Observable<Array<ItemTaskRequest>> {
    return of();
  }

  public deleteTaskRequest(requestId: string): Observable<Array<number>> {
    return of();
  }
}
