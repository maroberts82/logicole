import {Injectable} from '@angular/core';
import {SearchCriterion} from '../../../models/search-criterion.model';
import {SearchInput} from '../../../models/search-input.model';
import {LoggerService} from '@lc-logger-service';
import {HttpClient} from '@angular/common/http';
import {AuthenticationService} from '@lc-services/*';
import {LoaderService} from '../../../services/loader.service';
import {ApiConstants} from '@lc-constants/*';
import {ApiService} from '../../../services/api.service';
import {Observable, of} from 'rxjs';
import {AssemblageItem} from '../models/assemblage-item.model';

export class AssemblageAllowanceApiServiceMock {

  constructor() { }

  public getAssemblagesWithItem(searchText: string, searchCriteria: SearchCriterion[]) {
  }

  public getAssemblagesWithoutItem(searchText: string, searchCriteria: SearchCriterion[]) {
  }

  public updateAssemblageItems(assemblageItemsToUpdate: AssemblageItem[]) {
  }

  public addAssemblageItems(assemblageItemsToAdd: AssemblageItem[]): Observable<AssemblageItem[]> {
    return of([new AssemblageItem()]);
  }
}
