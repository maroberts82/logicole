import {Component, OnDestroy, OnInit} from '@angular/core';
import {Subject} from 'rxjs';
import {AssetManagementBulkUpdateService} from '../../../../services/asset-management-bulk-update.service';
import {ReferenceBulkUpdate} from '../../../../models/reference-bulk-update.model';
import {ReferenceDocument} from '../../../../models/reference-document.model';

@Component({
  selector: 'equipment-record-bulk-update-references',
  templateUrl: './references.component.html',
  styleUrls: []
})
export class ReferencesComponent implements OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(public assetManagementBulkUpdateService: AssetManagementBulkUpdateService) { }

  public ngOnInit() {
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public initializeReferencesField(): void {
    this.assetManagementBulkUpdateService.referencesUpdatedValues = [];
    this.addReferenceDocument();
    this.assetManagementBulkUpdateService.refreshTypeSelections();
  }

  public addReferenceDocument(): void {
    const referenceUpdate: ReferenceBulkUpdate = new ReferenceBulkUpdate(
      {updateAction: 'ADD', referenceDocument: new ReferenceDocument()});
    this.assetManagementBulkUpdateService.referencesUpdatedValues.push(referenceUpdate);
  }

  public removeReferenceUpdate(index: number): void {
    this.assetManagementBulkUpdateService.referencesUpdatedValues.splice(index, 1);
  }

}
