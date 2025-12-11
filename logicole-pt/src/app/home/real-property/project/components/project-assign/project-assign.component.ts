import {Component, Input} from '@angular/core';
import {Project} from '../../models/project.model';

@Component({
  selector: 'lc-project-assign',
  templateUrl: './project-assign.component.html'
})
export class ProjectAssignComponent {
  @Input() public project: Project;
  @Input() public isEditable: boolean;
}
