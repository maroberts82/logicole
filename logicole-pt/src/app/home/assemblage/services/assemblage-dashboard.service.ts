import {Injectable} from '@angular/core';
import {Assemblage} from '../models/assemblage.model';

@Injectable({
  providedIn: 'root'
})
export class AssemblageDashboardService {

  public allMissingBuildControlNumberSearchSummaries: Array<Assemblage> = [];
  public displayMissingBuildControlNumberSearchSummaries: Array<Assemblage> = [];

  public allMissingInventoryCycleSearchSummaries: Array<Assemblage> = [];
  public displayMissingInventoryCycleSearchSummaries: Array<Assemblage> = [];

  public allUpcomingInventoriesSearchSummaries: Array<Assemblage> = [];
  public displayUpcomingInventoriesSearchSummaries: Array<Assemblage> = [];

  public allMissingFundSearchSummaries: Array<Assemblage> = [];
  public displayFundSearchSummaries: Array<Assemblage> = [];

  constructor() { }
}
