import {MaintenanceProcedureSummary} from '../models/maintenance-procedure-summary.model';
import {BulkResponse} from '../models/bulk/bulk-response.model';
import {Observable, of} from 'rxjs';

export class MaintenanceProcedureBulkUpdateServiceMock {
  public readonly STATUS_OPTION = 1;

  public fieldOptions: any[] = [
    {text: 'Record Status', value: this.STATUS_OPTION}
  ];

  public fieldToUpdate: number;
  public isActive: boolean;
  public maintenanceProcedures: MaintenanceProcedureSummary[] = [];
  public bulkResults: BulkResponse[] = [];

  constructor() {
  }

  public resetFields(): void {

  }

  public bulkUpdateStatus(ids: string[]): Observable<BulkResponse[]> {
    return of();
  }
}
