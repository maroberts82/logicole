import {Component, Input, OnDestroy, OnInit} from '@angular/core';
import {Project} from '../../models/project.model';
import {Journal} from '../../../../../models/journal.model';
import {ProjectService} from '../../../services/project.service';
import {Subject} from 'rxjs';
import {ElementConstants} from '@lc-constants/*';
import {PermissionService} from '../../../../../services/permission.service';

@Component({
  selector: 'lc-project-journals',
  templateUrl: './project-journals.component.html'
})
export class ProjectJournalsComponent implements OnDestroy, OnInit {
  private destroy$: Subject<boolean> = new Subject<boolean>();
  public canAddJournals: boolean;

  @Input() public project: Project;
  @Input() public isEditable: boolean;
  constructor(public projectService: ProjectService, private permissionService: PermissionService) { }

  public ngOnInit(): void {
    if (this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_PROJECT_JOURNAL_ADD)){
      this.canAddJournals = true;
    }
  }

  public onSaveCallback(journalToSave: Journal) {
    this.projectService.saveProjectJournal(this.project.id, journalToSave, this.destroy$)
      .subscribe(project => {
        this.project = project;
      });
  }

  public onRemoveCallback(journalToBeDeleted: Journal) {
    this.projectService.deleteProjectJournal(this.project.id, journalToBeDeleted.journalId, this.destroy$)
      .subscribe(project => {
        this.project = project;
        if (!this.project.journals) {
          this.project.journals = [];
        }
      });
  }

  public onRefreshCallback() {
    this.projectService.getProjectJournals(this.project.id, this.destroy$)
      .subscribe(journals => {
        this.project.journals = journals;
      });
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }
}
