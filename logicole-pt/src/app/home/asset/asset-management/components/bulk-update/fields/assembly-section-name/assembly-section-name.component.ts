import {Component, OnDestroy, OnInit} from '@angular/core';
import {AssetService} from '../../../../services/asset.service';
import {AssetManagementBulkUpdateService} from '../../../../services/asset-management-bulk-update.service';
import {Subject} from 'rxjs';
import {takeUntil, tap} from 'rxjs/operators';
import {SectionSummary} from '../../../../../../real-property/section/models/section-summary.model';

@Component({
  selector: 'equipment-record-bulk-update-assembly-section-name',
  templateUrl: './assembly-section-name.component.html',
  styles: []
})
export class AssemblySectionNameComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public isLoadingSections: boolean = false;
  public sectionOptions: Array<SectionSummary> = [];
  public allSameFacility: string;

  constructor(private assetService: AssetService,
              public assetManagementBulkUpdateService: AssetManagementBulkUpdateService) { }

  public ngOnInit() {
    this.allSameFacility = this.assetManagementBulkUpdateService.getAllSameFacilityId();
    this.loadSections();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private loadSections(): void {
    if (this.allSameFacility) {
      this.getSections(this.allSameFacility);
    }
  }

  private getSections(facilityId: string): void {
    if (facilityId) {
      this.isLoadingSections = true;
      const facilityIdList: Array<string> = [].concat(facilityId);
      this.assetService.getSectionNames(facilityIdList).pipe(
        tap(() => this.isLoadingSections = false),
        takeUntil(this.destroy$)
      ).subscribe(results => {
        this.sectionOptions = results;
      });
    } else {
      this.sectionOptions = [];
    }
  }

}
