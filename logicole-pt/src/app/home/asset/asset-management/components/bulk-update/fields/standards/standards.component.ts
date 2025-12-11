import {Component, OnDestroy, OnInit} from '@angular/core';
import {Subject} from 'rxjs';
import {AssetService} from '../../../../services/asset.service';
import {AssetManagementBulkUpdateService} from '../../../../services/asset-management-bulk-update.service';
import {StandardsBulkUpdate} from '../../../../models/standards-bulk-update.model';
import {Standards} from '../../../../../../work-orders/models/standards.model';
import {RegulatoryComplianceCodeRef} from '../../../../../maintenance-procedures/models/regulatory-compliance-code-ref.model';
import {RegulatoryComplianceSubject} from '../../../../../maintenance-procedures/models/regulatory-compliance-subject.model';
import {takeUntil, tap} from 'rxjs/operators';

@Component({
  selector: 'equipment-record-bulk-update-standards',
  templateUrl: './standards.component.html',
  styleUrls: []
})
export class StandardsComponent implements OnInit , OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public rcCodeRefs: Array<RegulatoryComplianceCodeRef> = [];
  public rcSubjects: Array<RegulatoryComplianceSubject> = [];
  public isLoadingRcCodes: boolean = false;
  public isLoadingRcSubjects: boolean = false;

  constructor(private assetService: AssetService,
              public assetManagementBulkUpdateService: AssetManagementBulkUpdateService) { }

  public ngOnInit() {
    this.loadRegulatoryDropdowns();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private loadRegulatoryDropdowns(): void {
    this.isLoadingRcCodes = true;
    this.isLoadingRcSubjects = true;
    this.assetService.getRcCodes().pipe(
      tap(() => this.isLoadingRcCodes = false),
      takeUntil(this.destroy$))
      .subscribe(rcCodes => {
        this.rcCodeRefs = rcCodes;
      });
    this.assetService.getRcSubjects().pipe(
      tap(() => this.isLoadingRcSubjects = false),
      takeUntil(this.destroy$))
      .subscribe(rcSubjects => {
        this.rcSubjects = rcSubjects;
      });
  }

  public initializeStandardsField(): void {
    this.assetManagementBulkUpdateService.standardsUpdatedValues = [];
    this.addStandardsDocument();
    this.assetManagementBulkUpdateService.refreshTypeSelections();
  }

  public addStandardsDocument(): void {
    const standardsBulkUpdate: StandardsBulkUpdate = new StandardsBulkUpdate(
      {updateAction: 'ADD', standards: new Standards()});
    this.assetManagementBulkUpdateService.standardsUpdatedValues.push(standardsBulkUpdate);
  }

  public removeStandardsUpdate(index: number): void {
    this.assetManagementBulkUpdateService.standardsUpdatedValues.splice(index, 1);
  }

  public onStandardsCodeChange(standards: Standards, event: RegulatoryComplianceCodeRef): void {
    if (event) {
      standards.regulatoryComplianceCodeRef = event;
    } else {
      standards.regulatoryComplianceCodeRef = new RegulatoryComplianceCodeRef();
    }
  }

  public onStandardsSubjectChange(standards: Standards, event: RegulatoryComplianceSubject): void {
    if (event) {
      standards.regulatoryComplianceSubject = event.name;
    } else {
      standards.regulatoryComplianceSubject = '';
    }
  }

}
