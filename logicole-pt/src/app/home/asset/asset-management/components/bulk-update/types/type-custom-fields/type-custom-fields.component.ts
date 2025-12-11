import {Component, OnDestroy, OnInit} from '@angular/core';
import {AssetService} from '../../../../services/asset.service';
import {Subject} from 'rxjs';
import {takeUntil, tap} from 'rxjs/operators';
import {CustomFieldRef} from '../../../../../../../models/custom-field-ref.model';
import {UtilService} from '../../../../../../../services/util.service';

@Component({
  selector: 'equipment-record-type-custom-fields',
  templateUrl: './type-custom-fields.component.html',
  styles: []
})
export class TypeCustomFieldsComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public isLoadingCustomFieldRefs: boolean = false;
  public assetCustomFieldRefs: Array<CustomFieldRef> = [];

  constructor(private assetService: AssetService,
              private utilService: UtilService) { }

  public ngOnInit() {
    this.getAssetCustomFieldRefs();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private getAssetCustomFieldRefs(): void {
    this.isLoadingCustomFieldRefs = true;
    this.assetService.getAssetCustomFieldRefs().pipe(
      tap(() => this.isLoadingCustomFieldRefs = false),
      takeUntil(this.destroy$)
    ).subscribe(results => {
      this.assetCustomFieldRefs = this.utilService.sortResults(results, 'label', true);
    });
  }

}
