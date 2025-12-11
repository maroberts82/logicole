import {Injectable} from '@angular/core';
import {MaintenanceProceduresApiService} from './maintenance-procedures-api.service';
import {MaintenanceProcedureSummary} from '../models/maintenance-procedure-summary.model';
import {BulkResponse} from '../models/bulk/bulk-response.model';
import {tap} from 'rxjs/operators';
import {Observable} from 'rxjs';

@Injectable()
export class MaintenanceProcedureBulkUpdateService {
  public readonly STATUS_OPTION = 1;

  public fieldOptions: any[] = [
    {text: 'Record Status', value: this.STATUS_OPTION}
  ];

  public fieldToUpdate: number;
  public isActive: boolean;
  public maintenanceProcedures: MaintenanceProcedureSummary[] = [];
  public displayData: MaintenanceProcedureSummary[] = [];
  public bulkResults: BulkResponse;

  constructor(private maintenanceProceduresApiService: MaintenanceProceduresApiService) {
  }

  public resetFields(): void {
    this.fieldToUpdate = null;
    this.isActive = null;
  }

  public bulkUpdateStatus(ids: string[]): Observable<BulkResponse> {
    return this.maintenanceProceduresApiService.bulkUpdateStatus(ids, this.isActive).pipe(
      tap(results => this.bulkResults = results));
  }
}
