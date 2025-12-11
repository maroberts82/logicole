import {Injectable} from '@angular/core';
import {AssemblageItem} from '../models/assemblage-item.model';

@Injectable({
  providedIn: 'root'
})
export class AssemblageAllowanceService {

  public allSearchSummariesOnAssemblage: Array<AssemblageItem> = [];
  public displaySearchSummariesOnAssemblage: Array<AssemblageItem> = [];

  public allSearchSummariesNotOnAssemblage: Array<AssemblageItem> = [];
  public displaySearchSummariesNotOnAssemblage: Array<AssemblageItem> = [];

  constructor() { }
}
