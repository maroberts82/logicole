import {Injectable} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {DueInApiService} from './duein-api.service';
import {DueIn} from '../../models/duein.model';
import {Observable} from 'rxjs';
import {SearchCriterion} from '../../../../models/search-criterion.model';
import {SearchInput} from '../../../../models/search-input.model';
import {Attachment, FacetOption, Note} from '@lc-app-models';
import {Receipt} from '../../models/receipt.model';
import {UtilService} from '../../../../services/util.service';


@Injectable(
  {providedIn: 'root'}
)
export class DueInService {

  public searchInput: string = '';
  public facets: FacetOption[];
  public aggregations: any[];
  public rawDueIns: DueIn[] = [];
 
  public autoReceiptsOff: boolean = false;

  public selectedReceiptsForReceiving: Receipt[] = [];

  public scannerInput: boolean = false;

  constructor(private logger: LoggerService,
              private utilService: UtilService,
              private dueinApiService: DueInApiService) {
  }

  public addReceipt(receipt) {
    return this.dueinApiService.addReceipt(receipt);
  }

  // pretending this is coming from the BT / endpoint
  public getAllDueIns() {
    return this.dueinApiService.getAllDueIns();
  }

  public getDueInsByBuyerId(buyerId): Observable<Array<DueIn>>  {
    return this.dueinApiService.getDueInsByBuyerId(buyerId);
  }

  public getDueInSearchResults(searchText: string, buyerId: string, searchCriteria: SearchCriterion[]) {
    const searchInput = new SearchInput();
    searchInput.searchText = searchText;
    searchInput.searchCriteria = searchCriteria;
    return this.dueinApiService.getDueInSearchResults(buyerId, this.scannerInput, searchInput);
  }

  public processSelectedReceipts(receipts: Receipt[]): Observable<Receipt[]> {
    return this.dueinApiService.processSelectedReceipts(receipts);
  }

}
