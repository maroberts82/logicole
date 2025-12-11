import {Component, Input, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {ProjectService} from '../../../../../services/project.service';
import {takeUntil} from 'rxjs/operators';
import {UtilService} from '../../../../../../../services/util.service';
import {ProjectLookupService} from '../../../../../services/project-lookup.service';
import {ProjectImpact} from '../../../../models/project-impact.model';
import {DatePipe} from '@angular/common';
import {NgForm} from '@angular/forms';

@Component({
  selector: 'lc-project-impact-details',
  templateUrl: './project-impact-details.component.html'
})
export class ProjectImpactDetailsComponent implements OnInit, OnDestroy {
  private _isEditing: boolean;
  @ViewChild('impactEditDetailsForm', { static: true }) public impactEditDetailsForm: NgForm;
  @Input() public impact: ProjectImpact = new ProjectImpact();
  @Input() get isEditing(): boolean {
    return this._isEditing;
  }
  set isEditing(value: boolean) {
    this._isEditing = value;
    if (value) {
      this.getProjectImpactReasons();
      this.getProjectImpactTypes();
    }
  }

  private destroy$: Subject<boolean> = new Subject<boolean>();
  public impactReasonList: string[] = [];
  public impactTypeList: string[] = [];
  private loadingImpactReasonList: boolean;
  private loadingImpactTypeList: boolean;
  public dateCompareErrorMessage: string = 'End Date/Time must be after Start Date/Time';
  public dateTimeFormat: string = 'yyyy-MM-dd HH:mm';

  constructor(public projectService: ProjectService,
              private projectLookupService: ProjectLookupService,
              public utilService: UtilService,
              public datePipe: DatePipe) {
  }

  public ngOnInit() {
    this.impact.durationMilliseconds = this.utilService.calculateDatetimeDuration(this.impact.impactStartDate, this.impact.impactEndDate);
    this.impact.durationText = this.utilService.formatDatetimeDuration(this.impact.durationMilliseconds);
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public getProjectImpactReasons(): void {
    if (this.utilService.isArrayNullOrEmpty(this.impactReasonList)) {
      this.loadingImpactReasonList = true;
      this.projectLookupService.getProjectImpactReasons()
        .pipe(takeUntil(this.destroy$))
        .subscribe(result => {
          this.impactReasonList = result;
          this.impactReasonList.sort();
          this.loadingImpactReasonList = false;
        });
    }
  }

  public getProjectImpactTypes(): void {
    if (this.utilService.isArrayNullOrEmpty(this.impactTypeList)) {
      this.loadingImpactTypeList = true;
      this.projectLookupService.getProjectImpactTypes()
        .pipe(takeUntil(this.destroy$))
        .subscribe(result => {
          this.impactTypeList = result;
          this.impactTypeList.sort();
          this.loadingImpactTypeList = false;
        });
    }
  }

  public updateDuration() {
    this.impact.durationMilliseconds = this.utilService.calculateDatetimeDuration(this.impact.impactStartDate, this.impact.impactEndDate);
    this.impact.durationText = this.utilService.formatDatetimeDuration(this.impact.durationMilliseconds);
  }
}
