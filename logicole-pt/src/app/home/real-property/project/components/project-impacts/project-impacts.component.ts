import {Component, Input} from '@angular/core';
import {Project} from '../../models/project.model';

@Component({
  selector: 'lc-project-impacts',
  templateUrl: './project-impacts.component.html'
})
export class ProjectImpactsComponent {
  @Input() public project: Project;
  @Input() public isEditable: boolean;
}
