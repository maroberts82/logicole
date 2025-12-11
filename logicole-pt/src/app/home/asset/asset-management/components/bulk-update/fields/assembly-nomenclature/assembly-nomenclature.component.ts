import {Component, OnDestroy, OnInit} from '@angular/core';
import {Subject} from 'rxjs';
import {TextValue} from '../../../../../../../models/text-value.model';
import {UtilService} from '../../../../../../../services/util.service';
import {AssetManagementBulkUpdateService} from '../../../../services/asset-management-bulk-update.service';
import {NomenclatureDetailsService} from '../../../../../classification/nomenclature/services/nomenclature-details.service';
import {takeUntil, tap} from 'rxjs/operators';

@Component({
  selector: 'equipment-record-bulk-update-assembly-nomenclature',
  templateUrl: './assembly-nomenclature.component.html',
  styles: []
})
export class AssemblyNomenclatureComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public nomenclatureOptions: Array<TextValue> = null;
  public isLoadingNomenclatures: boolean;

  constructor(private utilService: UtilService,
              public assetManagementBulkUpdateService: AssetManagementBulkUpdateService,
              private nomenclatureDetailsService: NomenclatureDetailsService) { }

  public ngOnInit() {
    this.loadNomenclatures();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public loadNomenclatures(): void {
    this.isLoadingNomenclatures = true;
    this.nomenclatureDetailsService.getRealPropertyEquipmentNomenclatures().pipe(
      tap(() => this.isLoadingNomenclatures = false),
      takeUntil(this.destroy$)
    ).subscribe(results => {
      const sortedResults = this.utilService.sortByName(results, 'nomenclatureText');
      this.nomenclatureOptions = sortedResults.map(type => {
        return {
          text: `${type.nomenclatureCode} - ${type.nomenclatureText}`,
          value: type.id
        };
      });
    });
  }

}
