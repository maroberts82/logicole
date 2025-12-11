import {Component, EventEmitter, OnInit, Output} from '@angular/core';
import {Consultant} from '../../models/consultant.model';
import {ConsultantService} from '../../services/consultant.service';

@Component({
  selector: 'lc-consultant-main-card',
  templateUrl: './consultant-main-card.component.html',
  styleUrls: []
})
export class ConsultantMainCardComponent implements OnInit {

  @Output() public updateConsultant: EventEmitter<Consultant> = new EventEmitter<Consultant>();
  public isEditingMainCard: boolean = false;

  constructor(public consultantService: ConsultantService) { }

  public ngOnInit(): void {
  }

  public setEdit(isEditing: boolean): void {
    this.isEditingMainCard = isEditing;
    this.consultantService.editingAnyComponent = isEditing;
  }

}
