import {Injectable} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {ApiService} from '../../../services/api.service';
import {Observable, pipe} from 'rxjs';
import {AuthenticationService, LoggerService} from '@lc-services/*';
import {ApiConstants} from '@lc-constants/*';
import {LoaderService} from '../../../services/loader.service';
import {PurchaseCard} from '../models/purchase-card.model';
import {UserProfileRef} from '../../../models/user-profile-ref.model';
import {OrganizationRef} from '@lc-app-models';
import {WorkflowApiService} from '../../../common-components/lc-workflow/models/workflow-api.service';
import {WorkflowItem} from '../../../common-components/lc-workflow/models/workflow-item';
import {WorkflowAction} from '../../../common-components/lc-workflow/models/workflow-action.model';
import {WorkflowStepSummary} from '../../../common-components/lc-workflow/models/workflow-step-summary.model';
import {map} from 'rxjs/operators';

@Injectable({
  providedIn: 'root'
})
export class PurchaseCardApiService extends ApiService implements WorkflowApiService {
  private serviceName: string = 'PurchaseCardApiService';
  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.PURCHASE_CARD_API, logger, http, authenticationService, loaderService);
    this.logger.debug(`${this.serviceName} - Start`);
  }

  public getPurchaseCardsBySearchText(searchText: String, userProfileId: String): Observable<PurchaseCard[]> {
    return this.get(`getPurchaseCardsBySearchText?searchText=${searchText}&userProfileId=${userProfileId}`);
  }

  public getPurchaseCardsByRef(userProfileRef: UserProfileRef): Observable<PurchaseCard[]> {
    return this.post('getPurchaseCardsByRef', userProfileRef);
  }

  public createPurchaseCard(purchaseCard: PurchaseCard): Observable<PurchaseCard> {
    return this.post('createPurchaseCard', purchaseCard);
  }

  public getPurchaseCardsByOrg(organizationRef: OrganizationRef): Observable<PurchaseCard[]> {
    return this.post('getPurchaseCardsByOrg', organizationRef);
  }

  public getPurchaseCardById(id: string): Observable<PurchaseCard> {
    return this.get(`getPurchaseCardById?id=${id}`).pipe(map(purchaseCard => new PurchaseCard(purchaseCard)));
  }

  public updatePurchaseCard(purchaseCard: PurchaseCard): Observable<PurchaseCard> {
    return this.post('updatePurchaseCard', purchaseCard);
  }

  public takeAction(workflowItem: WorkflowItem, workflowAction: WorkflowAction): Observable<WorkflowItem> {
    return this.post(workflowAction.apiEndpointName, workflowItem);
  }

  public buildWorkflowStepSummary(workflowItem: WorkflowItem): Observable<WorkflowStepSummary[]> {
    return this.post('buildWorkflowStepSummary', workflowItem);
  }

  public getApprovingOfficials(profile: UserProfileRef):  Observable<UserProfileRef[]> {
    return this.post(`getApprovingOfficials`, profile);
  }

  public getApprovedCardholderProfiles(): Observable<UserProfileRef[]> {
    return this.get(`getApprovedCardholderProfiles`);
  }

  public getPurchaseCardTypes(): Observable<string[]> {
    return this.get(`getPurchaseCardTypes`);
  }

  public getPurchaseCardSubTypes(): Observable<string[]> {
    return this.get(`getPurchaseCardSubTypes`);
  }

  public getPurchaseCardFundingSourceTypes(): Observable<string[]> {
    return this.get(`getPurchaseCardFundingSourceTypes`);
  }

}

