import {Injectable, OnDestroy} from '@angular/core';
import {LoggerService} from '@lc-services/*';
import {InventoryManagementApiService} from './inventory-management-api.service';
import {Observable, Subject} from 'rxjs';
import {finalize, map} from 'rxjs/operators';

@Injectable()
export class InventoryManagementStateService {

  private subject: Subject<any[]> = new Subject<any[]>();
  public gridData$: Observable<any[]> = this.subject.asObservable();
  public gridLoading: boolean = false;

  public selectedDodaacIds: Array<string> = [];

  private serviceName: string = 'InventoryManagementStateService';

  constructor(private logger: LoggerService,
              private inventoryManagementApiService: InventoryManagementApiService) {
    this.logger.debug(`${this.serviceName} - Start`);
  }

  public retrieveGridData(): void {
    this.gridLoading = true;
    this.inventoryManagementApiService.getInventoryList(this.selectedDodaacIds).pipe(
      map(result => this.inventoryManagementApiService.flattenInventoryData(result)),
      finalize(() => this.gridLoading = false)
    ).subscribe(data => this.subject.next(data));
  }

}
