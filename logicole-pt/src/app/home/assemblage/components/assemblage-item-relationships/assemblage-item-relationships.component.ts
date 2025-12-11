import {Component, EventEmitter, Input, OnChanges, OnDestroy, OnInit, Output} from '@angular/core';
import {AssemblageItem} from '../../models/assemblage-item.model';
import {ElementAssemblageConstants} from '../../constants/element-assemblage.constants';
import {Subject} from 'rxjs';
import {UtilService} from '../../../../services/util.service';

@Component({
  selector: 'lc-assemblage-item-relationships',
  templateUrl: './assemblage-item-relationships.component.html'
})
export class AssemblageItemRelationshipsComponent implements OnInit, OnChanges, OnDestroy {

  @Input() public assemblageItem: AssemblageItem = new AssemblageItem();

  @Output() public editingItem = new EventEmitter<boolean>();

  public editElement: string = ElementAssemblageConstants.ASSEMBLAGE_EDIT;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private utilService: UtilService) { }

  public ngOnInit(): void {
  }

  public ngOnChanges() {
    this.setEditing(false, '');
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public setEditing(isEditing: boolean, currentEdit: string) {
    if (!this.utilService.isNullOrUndefined(this.assemblageItem)) {
      this.assemblageItem.currentEdit = isEditing ? currentEdit : '';
    }
    this.editingItem.emit(isEditing);
  }
}
