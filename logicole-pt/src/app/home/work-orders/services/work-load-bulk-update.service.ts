import {Injectable} from '@angular/core';
import {WorkOrdersApiService} from './work-orders-api.service';
import {Observable} from 'rxjs';
import {WorkLoadSummary} from '../models/work-load-summary.model';
import {LoggerService} from '@lc-logger-service';
import {BulkResponse} from '../models/bulk/bulk-response.model';
import {tap} from 'rxjs/operators';
import {WorkLoadSearchCriteria} from '../models/work-load-search-criteria.model';

@Injectable({
  providedIn: 'root'
})
export class WorkLoadBulkUpdateService {

  public readonly OPEN_FIELD_OPTION: number = 1;
  public readonly DEFER_FIELD_OPTION: number = 2;
  public readonly UNDEFER_FIELD_OPTION: number = 3;
  public readonly SET_SECTION_INSPECTION_FIELD_OPTION: number = 4;
  public readonly REMOVE_SECTION_INSPECTION_FIELD_OPTION: number = 5;
  public fieldOptions: any[] = [];
  public fieldToUpdate: number;
  public workOrders: WorkLoadSummary[];
  public reason: string;
  public bulkResults: BulkResponse = new BulkResponse();
  public workLoadSearchCriteria: WorkLoadSearchCriteria;

  constructor(private logger: LoggerService,
              private workOrdersApiService: WorkOrdersApiService) {
  }

  public buildWorkLoadNextMonthFieldOptions(): void {
    this.fieldOptions = [
      {text: 'Open Work Orders', value: this.OPEN_FIELD_OPTION},
      {text: 'Defer', value: this.DEFER_FIELD_OPTION},
      {text: 'Un-Defer', value: this.UNDEFER_FIELD_OPTION},
      {text: 'Set Section Inspection', value: this.SET_SECTION_INSPECTION_FIELD_OPTION},
      {text: 'Remove Section Inspection', value: this.REMOVE_SECTION_INSPECTION_FIELD_OPTION}
    ];
  }

  public buildWorkLoadFieldOptions(): void {
    this.fieldOptions = [
      {text: 'Defer', value: this.DEFER_FIELD_OPTION},
      {text: 'Un-Defer', value: this.UNDEFER_FIELD_OPTION},
      {text: 'Set Section Inspection', value: this.SET_SECTION_INSPECTION_FIELD_OPTION},
      {text: 'Remove Section Inspection', value: this.REMOVE_SECTION_INSPECTION_FIELD_OPTION}
    ];
  }

  public resetBulkUpdate(): void {
    this.fieldToUpdate = null;
    this.reason = null;
  }

  public confirmBulkUpdates(): Observable<BulkResponse> {
    let updateMethod;
    const workOrderIds = this.workOrders.map(workOrder => workOrder.id);
    switch (this.fieldToUpdate) {
      case this.OPEN_FIELD_OPTION:
        updateMethod = this.workOrdersApiService.bulkOpenWorkOrders(workOrderIds);
        break;
      case this.DEFER_FIELD_OPTION:
        updateMethod = this.workOrdersApiService.updateWorkOrdersIsDeferred(workOrderIds, true, this.reason);
        break;
      case this.UNDEFER_FIELD_OPTION:
        updateMethod = this.workOrdersApiService.updateWorkOrdersIsDeferred(workOrderIds, false, this.reason);
        break;
      case this.SET_SECTION_INSPECTION_FIELD_OPTION:
        updateMethod = this.workOrdersApiService.updateSectionInspectionForWorkOrders(workOrderIds, true);
        break;
      case this.REMOVE_SECTION_INSPECTION_FIELD_OPTION:
        updateMethod = this.workOrdersApiService.updateSectionInspectionForWorkOrders(workOrderIds, false);
        break;
      default:
        this.logger.error('unknown bulk update field');
    }
    return updateMethod.pipe(
      tap((bulkResponse: BulkResponse) => this.bulkResults = bulkResponse)
    );
  }

}
