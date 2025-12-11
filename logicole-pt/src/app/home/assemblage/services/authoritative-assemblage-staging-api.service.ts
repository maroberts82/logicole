import { Injectable } from '@angular/core';
import {ApiService} from '../../../services/api.service';
import {LoggerService} from '@lc-logger-service';
import {HttpClient} from '@angular/common/http';
import {AuthenticationService} from '@lc-services/*';
import {LoaderService} from '../../../services/loader.service';
import {ApiConstants} from '@lc-constants/*';
import {Observable} from 'rxjs';
import {AuthoritativeAssemblage} from '../models/authoritative-assemblage.model';
import {WorkflowItem} from '../../../common-components/lc-workflow/models/workflow-item';
import {WorkflowStepSummary} from '../../../common-components/lc-workflow/models/workflow-step-summary.model';
import {WorkflowAction} from '../../../common-components/lc-workflow/models/workflow-action.model';
import {WorkflowApiService} from '../../../common-components/lc-workflow/models/workflow-api.service';
import {SearchInput} from '../../../models/search-input.model';
import {AuthoritativeAssemblageProduct} from '../models/authoritative-assemblage-product.model';
import {SearchCriterion} from '../../../models/search-criterion.model';

@Injectable({
  providedIn: 'root'
})
export class AuthoritativeAssemblageStagingApiService extends ApiService implements WorkflowApiService {

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.ASSEMBLAGE_STAGING_API, logger, http, authenticationService, loaderService);
  }

  public saveAuthoritativeAssemblageToStage(authoritativeAssemblage: AuthoritativeAssemblage, items: Array<AuthoritativeAssemblageProduct>): Observable<AuthoritativeAssemblage> {
    const authoritativeAssemblageInfo = {
      'authoritativeAssemblage': authoritativeAssemblage,
      'items': items
    };
    return this.post('saveAuthoritativeAssemblageToStage', authoritativeAssemblageInfo);
  }

  public sendForApproval(authoritativeAssemblage: AuthoritativeAssemblage, items: Array<AuthoritativeAssemblageProduct>): Observable<AuthoritativeAssemblage> {
    const authoritativeAssemblageInfo = {
      'authoritativeAssemblage': authoritativeAssemblage,
      'items': items
    };
    return this.post('sendForApproval', authoritativeAssemblageInfo);
  }

  public recall(authoritativeAssemblage: AuthoritativeAssemblage): Observable<AuthoritativeAssemblage> {
    return this.post('recall', authoritativeAssemblage);
  }

  public approve(authoritativeAssemblage: AuthoritativeAssemblage): Observable<AuthoritativeAssemblage> {
    return this.post('approve', authoritativeAssemblage);
  }

  public reject(authoritativeAssemblage: AuthoritativeAssemblage): Observable<AuthoritativeAssemblage> {
    return this.post('reject', authoritativeAssemblage);
  }

  public publish(authoritativeAssemblage: AuthoritativeAssemblage): Observable<AuthoritativeAssemblage> {
    return this.post('publish', authoritativeAssemblage);
  }

  public buildWorkflowStepSummary(workflowItem: WorkflowItem): Observable<WorkflowStepSummary[]> {
    return this.post('buildWorkflowStepSummary', workflowItem);
  }

  public takeAction(workflowItem: WorkflowItem, workflowAction: WorkflowAction): Observable<WorkflowItem> {
    return this.post(workflowAction.apiEndpointName, workflowItem);
  }

  public getSearchResultsAndAggregations(searchText: string) {
    const searchInput = new SearchInput();
    searchInput.searchText = searchText;
    return this.post('getAuthoritativeAssemblageStagingSearchResults', searchInput);
  }

  public getAuthoritativeAssemblageProductsInStageByIdIn(id: String): Observable<AuthoritativeAssemblageProduct[]> {
    return this.get(`getAuthoritativeAssemblageProductsInStageByIdIn?id=${id}`);
  }

  public getApprovedSearchResultsAndAggregations(searchCriteria: SearchCriterion[]) {
    const searchInput = new SearchInput();
    searchInput.searchCriteria = searchCriteria;
    return this.post('getAuthoritativeAssemblageStagingSearchResults', searchInput);
  }

  public moveStagingAuthoritativeAssemblagesToProduction(idList: Array<string>) {
    return this.post('moveStagingAuthoritativeAssemblagesToProduction', idList);
  }

  public moveApprovedStagingAuthoritativeAssemblagesToProduction() {
    return this.get('moveApprovedStagingAuthoritativeAssemblagesToProduction');
  }

  public getAuthoritativeAssemblagesByKeyFields(authoritativeAssemblagesToSearch: AuthoritativeAssemblage[]): Observable<AuthoritativeAssemblage[]> {
    return this.post('getAuthoritativeAssemblagesByKeyFields', authoritativeAssemblagesToSearch);
  }

}
