import {Component, EventEmitter, Input, OnChanges, OnDestroy, OnInit, Output, QueryList, ViewChildren} from '@angular/core';
import {AssemblageItem} from '../../models/assemblage-item.model';
import {ElementAssemblageConstants} from '../../constants/element-assemblage.constants';
import {Subject} from 'rxjs';
import {AssemblageApiService} from '../../services/assemblage-api.service';
import {LcDualListboxComponent} from '@lc-common-components';
import {takeUntil} from 'rxjs/operators';
import {UtilService} from '../../../../services/util.service';
import {NotificationService} from '@lc-services/*';
import {AssemblageItemRef} from '../../models/assemblage-item-ref.model';
import {AssemblageService} from '../../services/assemblage.service';
import {PermissionService} from '../../../../services/permission.service';

@Component({
  selector: 'lc-item-relationships-end-item',
  templateUrl: './assemblage-item-relationships-end-item.component.html'
})
export class AssemblageItemRelationshipsEndItemComponent implements OnInit, OnChanges, OnDestroy {

  @Input() public assemblageItem: AssemblageItem = new AssemblageItem();
  @Output() public editingItem = new EventEmitter<boolean>();

  public allowEdit: boolean = false;
  public isEditing: boolean = false;

  public editElement: string = ElementAssemblageConstants.ASSEMBLAGE_EDIT;
  public loadingAssemblageItems: boolean = false;
  public itemOptions: Array<any> = [];
  public selectedEndItems: Array<AssemblageItem> = [];
  public originalSelectedEndItems: Array<AssemblageItem> = [];

  private destroy$: Subject<boolean> = new Subject<boolean>();

  @ViewChildren('endListDualSelect') public endListDualSelect: QueryList<LcDualListboxComponent>;

  constructor(private assemblageApiService: AssemblageApiService,
              public assemblageService: AssemblageService,
              private utilService: UtilService,
              private permissionService: PermissionService,
              private notificationService: NotificationService) {
  }

  public ngOnInit(): void {
    this.allowEdit = this.permissionService.checkElements(this.editElement);
  }

  public ngOnChanges() {
    this.setEditing(false);
    this.loadSelectedEndItems();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private loadSelectedEndItems(): void {
    if (!this.utilService.isNullOrUndefined(this.assemblageItem) && !this.utilService.isNullOrEmpty(this.assemblageItem.id)) {
      this.assemblageApiService.getCurrentEndItems(this.assemblageItem.id)
        .pipe(takeUntil(this.destroy$))
        .subscribe(response => {
            this.selectedEndItems = response;
            this.loadAssemblageItems();
          }
        );
    }
  }

  private loadAssemblageItems(): void {
    this.loadingAssemblageItems = true;
    this.assemblageApiService.getItemsByAssemblageId(this.assemblageItem.assemblageRef.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe((items) => {
        this.itemOptions = items.map(item => {
          if ((!this.selectedEndItems.find(i => i.id === item.id)) && item.id !== this.assemblageItem.id) {
            return {
              value: item,
              text: item.catalogRef.catalogItemIdentifier + ' - ' + item.itemRef.shortItemDescription
            };
          }
        });
        this.itemOptions = this.itemOptions.filter(function (element) {
          return element !== undefined;
        });
        this.endListDualSelect.forEach(list => {
          list.initializeData(this.getSelectedEndOptions(), this.itemOptions);
        });
        this.loadingAssemblageItems = false;
      });
  }

  public onEditEndItem() {
    this.setEditing(true);
    this.assemblageService.isEditingDisabled = true;
    if (this.assemblageItem != null) {
      this.loadAssemblageItems();
    }
    this.originalSelectedEndItems = this.utilService.deepCopy(this.selectedEndItems);
  }

  public onSaveEndItem(): void {
    const itemsToUpdate = this.originalSelectedEndItems.filter(original => {
      return !this.selectedEndItems.find(selected => {
        return original.id === selected.id;
      });
    });
    itemsToUpdate.forEach(item => {
      for (let i = 0; i < item.endItemRef.length; i++) {
        if (item.endItemRef[i].id === this.assemblageItem.id) {
          item.endItemRef[i].id = null;
        }
      }
    });
    itemsToUpdate.push(...this.selectedEndItems);
    if (itemsToUpdate.length > 0) {
      this.assemblageApiService.saveEndItems(itemsToUpdate)
        .pipe(takeUntil(this.destroy$))
        .subscribe(() => {
          this.assemblageItem.supportItemRef = [];
          this.selectedEndItems.forEach(endItem => {
            const newItemRef = new AssemblageItemRef();
            newItemRef.id = endItem.id;
            this.assemblageItem.supportItemRef.push(newItemRef);
          });
          const supportItemUpdate: [AssemblageItem] = [this.assemblageItem];
          this.assemblageApiService.saveSupportItems(supportItemUpdate)
            .pipe(takeUntil(this.destroy$))
            .subscribe(() => {
              this.notificationService.successMsg('End Item Relationships were saved.');
              this.assemblageService.setEndSupportField(this.assemblageItem);
              this.setEditing(false);
              this.assemblageService.isEditingDisabled = false;
            });
        }, () => {
          this.notificationService.errorMsg('End Item Relationships were not saved.');
        });
    } else {
      this.notificationService.errorMsg('At least one item must be updated.');
    }
  }

  public onCancelEndItem(): void {
    this.setEditing(false);
    this.assemblageService.isEditingDisabled = false;
    this.selectedEndItems = this.originalSelectedEndItems;
    this.endListDualSelect.forEach(list => {
      list.initializeData(this.getSelectedEndOptions(), this.itemOptions);
    });
  }

  private setEditing(isEditing: boolean) {
    this.isEditing = isEditing;
    this.editingItem.emit(this.isEditing);
  }

  public onEndItemChange(endItems: Array<any>): void {
    this.selectedEndItems = endItems.map(endItem => {
      if (!this.selectedEndItems.includes(endItem.value)) {
        const newItemRef = new AssemblageItemRef();
        newItemRef.id = this.assemblageItem.id;
        endItem.value.endItemRef.push(newItemRef);
      }
      return endItem.value;
    });
  }

  public getSelectedEndOptions(): Array<any> {
    return this.selectedEndItems.map(endItem => {
      return {
        value: endItem,
        text: endItem.catalogRef.catalogItemIdentifier + ' - ' + endItem.itemRef.shortItemDescription
      };
    });
  }
}
