import {Component, Input, OnChanges, OnDestroy, OnInit, SimpleChanges, ViewChild} from '@angular/core';
import {StateNavigationService} from '@lc-services/*';
import {UtilService} from '../../../../../../services/util.service';
import {ElementConstants} from '@lc-constants/*';
import {PermissionService} from '../../../../../../services/permission.service';
import {ProjectService} from '../../../../services/project.service';
import {ProjectImpact} from '../../../models/project-impact.model';
import {Project} from '../../../models/project.model';
import {Subject} from 'rxjs';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {DatePipe} from '@angular/common';
import {ProjectImpactComponent} from '../project-impact/project-impact.component';

@Component({
  selector: 'lc-project-impact-list',
  templateUrl: './project-impact-list.component.html',
  providers: [DatePipe]
})
export class ProjectImpactListComponent implements OnInit, OnChanges, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();
  @Input() public newProject: boolean = false;
  @Input() public project: Project;
  @Input() public isEditable: boolean;

  public collapsed: boolean = false;
  public loadingImpacts: boolean = false;
  public impactsOnPage: ProjectImpact[] = [];
  public canEditImpacts: boolean = false;
  public isNewProjectImpact: boolean = false;
  public dateTimeFormat: string = 'yyyy-MM-dd HH:mm';
  public editingImpacts: boolean = false;

  @ViewChild('projectImpact') public projectImpactComponent: ProjectImpactComponent;
  @ViewChild('impactsTableWrapper') public impactsTableWrapperComponent: LcDataWrapperComponent;

  public impactsTableWrapperSettings: LcDataWrapperSettings = {
    id: 'impactsTableWrapper',
    title: '',
    dataFields: [
      {name: 'impactReason', label: 'Impact Reason', sortable: true, filterable: true, exportable: true},
      {name: 'impactType', label: 'Impact Type', sortable: true, filterable: true, exportable: true},
      {name: 'impactStartDate', label: 'Start Date', sortable: true, filterable: true, exportable: true},
      {name: 'impactEndDate', label: 'End Date', sortable: true, filterable: true, exportable: true},
      {
        name: 'impactDuration',
        label: 'Duration',
        dataType: 'number',
        sortable: false,
        filterable: false,
        exportable: false
      }
    ],
    showRefresh: true,
    showExport: true,
    paginationSettings: {
      itemsPerPage: 10
    },
    isInnerObject: true
  };
  public impactsPagingSelections: number[] = [5, 10, 25, 50, 75, 100];

  constructor(public projectService: ProjectService,
              public permissionService: PermissionService,
              public navigationService: StateNavigationService,
              public utilService: UtilService,
              public datePipe: DatePipe) {
    this.projectService.displayImpactDetails = false;
  }

  public ngOnChanges(changes: SimpleChanges) {
    if (changes && changes.project && !changes.project.firstChange) {
      if (!this.utilService.compareObjectsById(changes.project.previousValue, changes.project.currentValue)) {
        this.projectService.displayImpactDetails = false;
        this.projectService.setCurrentImpact(new ProjectImpact());
      }
      this.refreshProjectImpacts();
    }
  }

  public ngOnInit() {
    this.calculateImpactDuration();
    this.canEditImpacts = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_PROJECT_IMPACT_UPDATE);
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public setEditing(value: boolean) {
    this.editingImpacts = value;
    this.projectService.editingChanged$.next(value);
  }

  public refreshProjectImpacts() {
    this.loadingImpacts = true;
    this.calculateImpactDuration();
    this.impactsTableWrapperComponent.populateDataList(this.project.impactList);
    this.loadingImpacts = false;
  }

  public impactDataUpdated(data: any): void {
    this.impactsOnPage = data.length ? data : [];
  }

  public impactAllDataUpdated(data: any) {
  }

  public onEditImpact(impact: ProjectImpact): void {
    this.projectService.setCurrentImpact(impact);
    this.projectService.displayImpactDetails = true;
  }

  public onAddNew(): void {
    this.projectService.setCurrentImpact(new ProjectImpact());
    this.isNewProjectImpact = true;
    this.setEditing(true);
    this.projectService.displayImpactDetails = true;
  }

  public onEdit() {
    this.isNewProjectImpact = false;
    this.projectImpactComponent.onEdit();
  }

  public onSave() {
    this.projectImpactComponent.onSave();
  }

  public onCancel() {
    this.projectImpactComponent.onCancel();
    this.projectService.displayImpactDetails = false;
  }

  private calculateImpactDuration() {
    this.project.impactList.forEach(impact => {
      impact.durationMilliseconds = this.utilService.calculateDatetimeDuration(impact.impactStartDate, impact.impactEndDate);
      impact.durationText = this.utilService.formatDatetimeDuration(impact.durationMilliseconds);
    });
  }
}
