import {  Component,  EventEmitter, Input,  OnChanges,  OnDestroy,  OnInit,  Output,  QueryList,  ViewChildren} from '@angular/core';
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
  selector: 'lc-item-relationships-support-item',
  templateUrl: './assemblage-item-relationships-support-item.component.html'
})
export class AssemblageItemRelationshipsSupportItemComponent implements OnInit, OnChanges, OnDestroy {

  @Input() public assemblageItem: AssemblageItem = new AssemblageItem();
  @Output() public editingItem = new EventEmitter<boolean>();

  public allowEdit: boolean = false;
  public isEditing: boolean = false;
  public loadingAssemblageItems: boolean = false;

  public editElement: string = ElementAssemblageConstants.ASSEMBLAGE_EDIT;

  public itemOptions: Array<any> = [];
  public selectedSupportItems: Array<AssemblageItem> = [];
  public originalSelectedSupportItems: Array<AssemblageItem> = [];

  private destroy$: Subject<boolean> = new Subject<boolean>();

  @ViewChildren('supportListDualSelect') public supportListDualSelect: QueryList<LcDualListboxComponent>;

  constructor(private assemblageApiService: AssemblageApiService,
              public assemblageService: AssemblageService,
              private utilService: UtilService,
              private permissionService: PermissionService,
              private notificationService: NotificationService) { }

  public ngOnInit(): void {
  }

  public ngOnChanges() {
    this.setEditing(false);
    if (!this.utilService.isNullOrUndefined(this.assemblageItem) && !this.utilService.isStringNullOrEmpty(this.assemblageItem.id))  {
      this.loadSelectedSupportItems();
    }
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }
  private loadSelectedSupportItems(): void {
    this.assemblageApiService.getCurrentSupportItems(this.assemblageItem.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe(response => {
          this.selectedSupportItems = response;
          this.loadAssemblageItems();
        }
      );
  }

  private loadAssemblageItems(): void {
    this.loadingAssemblageItems = true;
    this.assemblageApiService.getItemsByAssemblageId(this.assemblageItem.assemblageRef.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe((items) => {
        this.itemOptions = items.map(item => {
          if ((!this.selectedSupportItems.find(i => i.id === item.id)) && item.id !== this.assemblageItem.id) {
            return {
              value: item,
              text: item.catalogRef.catalogItemIdentifier + ' - ' + item.itemRef.shortItemDescription
            };
          }
        });
        this.itemOptions = this.itemOptions.filter(function (element) {return element !== undefined; });
        this.supportListDualSelect.forEach(list => {
          list.initializeData(this.getSelectedSupportOptions(), this.itemOptions);
        });
        this.loadingAssemblageItems = false;
      });
  }

  public onEditSupportItem() {
    this.setEditing(true);
    this.assemblageService.isEditingDisabled = true;
    if (this.assemblageItem != null)  {
      this.loadAssemblageItems();
    }
    this.originalSelectedSupportItems = this.utilService.deepCopy(this.selectedSupportItems);
  }

  public onSaveSupportItem(): void {
    const itemsToUpdate = this.originalSelectedSupportItems.filter(original => {
      return !this.selectedSupportItems.find(selected => {
        return original.id === selected.id;
      });
    });
    itemsToUpdate.forEach(item => {
      for (let i = 0; i < item.supportItemRef.length; i++) {
        if (item.supportItemRef[i].id === this.assemblageItem.id) {
          item.supportItemRef[i].id = null;
        }
      }
    });
    itemsToUpdate.push(...this.selectedSupportItems);
    if (itemsToUpdate.length > 0) {
      this.assemblageApiService.saveSupportItems(itemsToUpdate)
        .pipe(takeUntil(this.destroy$))
        .subscribe(() => {
          this.assemblageItem.endItemRef = [];
          this.selectedSupportItems.forEach(supportItem => {
            const newItemRef = new AssemblageItemRef();
            newItemRef.id = supportItem.id;
            this.assemblageItem.endItemRef.push(newItemRef);
          });
          const endItemUpdate: [AssemblageItem] = [this.assemblageItem];
          this.assemblageApiService.saveEndItems(endItemUpdate)
            .pipe(takeUntil(this.destroy$))
            .subscribe(() => {
              this.notificationService.successMsg('Support Item Relationships were saved.');
              this.assemblageService.setEndSupportField(this.assemblageItem);
              this.setEditing(false);
              this.assemblageService.isEditingDisabled = false;
            });
        }, () => {
          this.notificationService.errorMsg('Support Item Relationships were not saved.');
        });
    } else {
      this.notificationService.errorMsg('At least one item must be updated.');
    }
  }

  public onCancelSupportItem(): void {
    this.setEditing(false);
    this.assemblageService.isEditingDisabled = false;
    this.selectedSupportItems = this.originalSelectedSupportItems;
    this.supportListDualSelect.forEach(list => {
      list.initializeData(this.getSelectedSupportOptions(), this.itemOptions);
    });
  }

  private setEditing(isEditing: boolean) {
    this.isEditing = isEditing;
    this.editingItem.emit(this.isEditing);
  }

  public onSupportItemChange(supportItems: Array<any>): void {

    this.selectedSupportItems = supportItems.map(supportItem => {
      if (!this.selectedSupportItems.includes(supportItem.value)) {
        const newItemRef = new AssemblageItemRef();
        newItemRef.id = this.assemblageItem.id;
        supportItem.value.supportItemRef.push(newItemRef);
      }
      return supportItem.value;
    });
  }

  public getSelectedSupportOptions(): Array<any> {
    return this.selectedSupportItems.map(supportItem => {
      return {
        value: supportItem,
        text: supportItem.catalogRef.catalogItemIdentifier + ' - ' + supportItem.itemRef.shortItemDescription
      };
    });
  }
}
