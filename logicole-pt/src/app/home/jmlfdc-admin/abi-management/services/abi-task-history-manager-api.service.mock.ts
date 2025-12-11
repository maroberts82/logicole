import {of} from 'rxjs';

export class AbiTaskHistoryManagerApiServiceMock {

  constructor() {
  }

  public getTaskHistoryByCategory(category: string) {
    return of();
  }

  public getTaskHistoryByRequestId(requestId: string) {
    return of();
  }

  public getTaskHistoryCategories() {
    return of();
  }

  public getTaskHistoryByCategoryRecordCount(category: string) {
    return of();
  }

  public getTaskHistoryByRequestIdRecordCount(requestId: string) {
    return of();
  }

  public downloadTaskHistoryFile(requestId: string) {
    return of();
  }
}
