import {Component, EventEmitter, Input, OnInit, Output} from '@angular/core';
import {PermissionService} from '../../../../../../services/permission.service';
import {Consultant} from '../../../models/consultant.model';
import {ElementConsultantConstants} from '../../../constants/element-consultant.constants';

@Component({
  selector: 'lc-consultant-view',
  templateUrl: './consultant-view.component.html',
  styleUrls: []
})
export class ConsultantViewComponent implements OnInit {

  @Input() public consultant: Consultant = new Consultant();
  @Output() public editChange: EventEmitter<boolean> = new EventEmitter<boolean>();

  public canEdit: boolean = false;

  constructor(private permissionService: PermissionService) { }

  public ngOnInit(): void {
    this.canEdit = this.permissionService.checkElements(ElementConsultantConstants.CONSULTANT_EDIT);
  }

  public clickEdit(): void {
    this.editChange.emit(true);
  }

}
