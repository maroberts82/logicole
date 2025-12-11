import {Component, EventEmitter, Input, OnDestroy, OnInit, Output} from '@angular/core';
import {ItemService} from '../../../../item-management/services/item.service';
import {ItemUpdateService} from '../../../../item-management/services/item-update.service';
import {ExpandCollapseEditService} from './services/expand-collapse-edit.service';

@Component({
  selector: 'lc-expand-collapse-with-edit',
  templateUrl: './lc-expand-collapse.component-with-edit.html',
  styleUrls: ['lc-expand-collapse-with-edit.component.scss']
})
export class LcExpandCollapseWithEditComponent implements OnInit, OnDestroy {

  @Input() public collapsed: boolean = false;
  @Input() public headerTitle: string;
  @Input() public id: string;
  @Input() public isPrimaryHeader: boolean;
  @Input() public isSideNav: boolean;
  @Input() public showEditButton: boolean;
  @Input() public showSaveCancelButtons: boolean;
  @Output() public editButtonClicked: EventEmitter<void> = new EventEmitter<void>();
  @Output() public saveButtonClicked: EventEmitter<void> = new EventEmitter<void>();
  @Output() public cancelButtonClicked: EventEmitter<void> = new EventEmitter<void>();

  constructor(public expandCollapseEditService: ExpandCollapseEditService,
              public itemUpdateService: ItemUpdateService) { }

  public ngOnInit() {
  }

  public onEditButtonClicked(): void {
    this.expandCollapseEditService.isCardBeingEdited = true;
    this.editButtonClicked.emit();
  }

  public onSaveButtonClicked(): void {
    this.expandCollapseEditService.isCardBeingEdited = false;
    this.expandCollapseEditService.conflictDetails = [];
    this.saveButtonClicked.emit();
  }

  public onCancelButtonClicked(): void {
    this.expandCollapseEditService.isCardBeingEdited = false;
    this.expandCollapseEditService.conflictDetails = [];
    this.cancelButtonClicked.emit();
  }

  public ngOnDestroy(): void {
    this.expandCollapseEditService.isCardBeingEdited = false;
    this.expandCollapseEditService.conflictDetails = [];
  }
}
