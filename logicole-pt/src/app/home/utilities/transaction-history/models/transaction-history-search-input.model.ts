import {RequestFilter} from '@lc-app-models';

export class TransactionHistorySearchInput {
  public queryString: string;
  public filters: Array<RequestFilter>;
  public searchWithinResults: Array<string> = [];
  public operator: string;
}
