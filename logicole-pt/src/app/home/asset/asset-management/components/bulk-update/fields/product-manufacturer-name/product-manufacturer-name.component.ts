import {Component, OnDestroy, OnInit} from '@angular/core';
import {UtilService} from '../../../../../../../services/util.service';
import {AssetService} from '../../../../services/asset.service';
import {AssetManagementBulkUpdateService} from '../../../../services/asset-management-bulk-update.service';
import {Subject} from 'rxjs';
import {BusinessContactRef} from '../../../../../../utilities/business-contacts/models/business-contact-ref.model';
import {takeUntil, tap} from 'rxjs/operators';

@Component({
  selector: 'equipment-record-bulk-update-product-manufacturer-name',
  templateUrl: './product-manufacturer-name.component.html',
  styles: []
})
export class ProductManufacturerNameComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public rpeManufacturerNameOptions: Array<BusinessContactRef> = [];
  public isLoadingRpeManufacturerNames: boolean = false;

  constructor(private utilService: UtilService,
              private assetService: AssetService,
              public assetManagementBulkUpdateService: AssetManagementBulkUpdateService) { }

  public ngOnInit() {
    this.getRPEManufacturerName();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private getRPEManufacturerName(): void {
    this.isLoadingRpeManufacturerNames = true;
    this.assetService.getRPEManufacturerNames().pipe(
      tap(() => this.isLoadingRpeManufacturerNames = false),
      takeUntil(this.destroy$)
    ).subscribe((results: Array<BusinessContactRef>) => {
      this.rpeManufacturerNameOptions = (results)
        ? this.utilService.sortByName(results, 'name')
        : [];
    });


  }

}
