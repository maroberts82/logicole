import {Component, EventEmitter, OnInit, Output} from '@angular/core';
import {ModalityService} from '../../services/modality.service';
import {Modality} from '../../models/modality.model';

@Component({
  selector: 'lc-modality-main-card',
  templateUrl: './modality-main-card.component.html',
  styleUrls: []
})
export class ModalityMainCardComponent implements OnInit {

  @Output() public updateModality: EventEmitter<Modality> = new EventEmitter<Modality>();
  public isEditingMainCard: boolean = false;

  constructor(public modalityService: ModalityService) { }

  public ngOnInit(): void {
  }

  public setEdit(isEditing: boolean): void {
    this.isEditingMainCard = isEditing;
    this.modalityService.editingAnyComponent = isEditing;
  }

}
