import {Component, Input} from '@angular/core';
import {Project} from '../../models/project.model';

@Component({
  selector: 'lc-project-contract',
  templateUrl: './project-contract.component.html'
})
export class ProjectContractComponent {
  @Input() public project: Project;
  @Input() public isEditable: boolean;
}
