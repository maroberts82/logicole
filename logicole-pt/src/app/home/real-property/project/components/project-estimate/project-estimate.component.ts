import {Component, Input} from '@angular/core';
import {Project} from '../../models/project.model';

@Component({
  selector: 'lc-project-estimate',
  templateUrl: './project-estimate.component.html',
})
export class ProjectEstimateComponent {
  @Input() public project: Project;
  @Input() public isEditable: boolean;
 }
