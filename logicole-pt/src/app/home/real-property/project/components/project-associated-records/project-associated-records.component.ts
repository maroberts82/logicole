import {Component, Input} from '@angular/core';
import {Project} from '../../models/project.model';

@Component({
  selector: 'lc-project-associated-records',
  templateUrl: './project-associated-records.component.html'
})
export class ProjectAssociatedRecordsComponent {
  @Input() public project: Project;
  @Input() public isEditable: boolean;
}
