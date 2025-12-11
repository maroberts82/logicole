import {Injectable} from '@angular/core';
import {SearchCriterion} from '../../../models/search-criterion.model';
import {SearchInput} from '../../../models/search-input.model';
import {LoggerService} from '@lc-logger-service';
import {HttpClient} from '@angular/common/http';
import {AuthenticationService} from '@lc-services/*';
import {LoaderService} from '../../../services/loader.service';
import {ApiConstants} from '@lc-constants/*';
import {ApiService} from '../../../services/api.service';
import {Observable} from 'rxjs';
import {AssemblageItem} from '../models/assemblage-item.model';

@Injectable({
  providedIn: 'root'
})
export class AssemblageAllowanceApiService extends ApiService {

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.ASSEMBLAGE_ALLOWANCE_API, logger, http, authenticationService, loaderService);
  }

  public getAssemblagesWithItem(searchText: string, searchCriteria: SearchCriterion[]) {
    const searchInput = new SearchInput();
    searchInput.searchText = searchText;
    searchInput.searchCriteria = searchCriteria;
    return this.post('getAssemblagesWithItem', searchInput);
  }

  public getAssemblagesWithoutItem(searchText: string, searchCriteria: SearchCriterion[]) {
    const searchInput = new SearchInput();
    searchInput.searchText = searchText;
    searchInput.searchCriteria = searchCriteria;
    return this.post('getAssemblagesWithoutItem', searchInput);
  }

  public updateAssemblageItems(assemblageItemsToUpdate: AssemblageItem[]) {
    return this.post('updateAssemblageItems', assemblageItemsToUpdate);
  }

  public addAssemblageItems(assemblageItemsToAdd: AssemblageItem[]): Observable<AssemblageItem[]> {
    return this.post('addAssemblageItems', assemblageItemsToAdd);
  }
}
