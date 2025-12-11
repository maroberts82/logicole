import {Observable, of} from 'rxjs';
import {WorkflowStepSummary} from '../../../common-components/lc-workflow/models/workflow-step-summary.model';
import {WorkflowItem} from '../../../common-components/lc-workflow/models/workflow-item';


export class PurchaseCardApiServiceMock {
  public buildWorkflowSummary(item: WorkflowItem): Observable<WorkflowStepSummary[]> {
    return of([]);
  }
  public buildWorkflowStepSummary(item: WorkflowItem): Observable<WorkflowStepSummary[]> {
    return of([]);
  }
  public getPurchaseCardTypes(): Observable<string[]> {
    return of([]);
  }
  public getPurchaseCardSubTypes(): Observable<string[]> {
    return of([]);
  }
  public getPurchaseCardFundingSourceTypes(): Observable<string[]> {
    return of([]);
  }
}
