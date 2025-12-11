import {Component, EventEmitter, OnDestroy, OnInit, Output} from '@angular/core';
import {Subject} from 'rxjs';
import {MedicalEquipmentService} from '../../services/medical-equipment.service';
import {takeUntil, tap} from 'rxjs/operators';
import {UtilService} from '../../../../../services/util.service';
import {NotificationService} from '@lc-services/*';
import {Item} from '../../../../catalog/models/item.model';
import {ItemRef} from '../../../../catalog/models/item-ref.model';

@Component({
  selector: 'lc-equipment-item-search',
  templateUrl: './equipment-item-search.component.html',
  styleUrls: []
})
export class EquipmentItemSearchComponent implements OnInit , OnDestroy {

  @Output() public productSelected = new EventEmitter<Item>();

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public itemSearchResults: ItemRef[] = [];
  public isSearchingItem: boolean = false;
  public isSearchClicked: boolean = false;
  public selectedItem: Item;
  public searchText: string = '';

  constructor(public medicalEquipmentService: MedicalEquipmentService,
              private notificationService: NotificationService,
              private utilService: UtilService) { }

  public ngOnInit() {
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public searchItems(): void {
    if (!this.utilService.isStringNullOrEmpty(this.searchText)) {
      this.isSearchClicked = true;
      this.isSearchingItem = true;
      this.selectedItem = null;
      this.productSelected.emit(this.selectedItem);
      this.medicalEquipmentService.findEquipmentItems(this.searchText)
        .pipe(
          tap(() => this.isSearchingItem = false),
          takeUntil(this.destroy$))
        .subscribe(products => {
          if (products) {
            this.itemSearchResults = products;
          } else {
            this.itemSearchResults = [];
          }
        });
    } else {
      this.notificationService.warningMsg('Please enter a search string');
    }
  }

  public clearSearchResults(): void {
    this.itemSearchResults = [];
    this.selectedItem = null;
    this.isSearchClicked = false;
    this.searchText = '';
  }

  public selectItem(itemRef: ItemRef): void {
    this.medicalEquipmentService.getItemById(itemRef.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe(item => {
        this.selectedItem = item;
        this.productSelected.emit(this.selectedItem);
      });
  }

  public clearItemSelection(): void {
    this.selectedItem = null;
    this.productSelected.emit(this.selectedItem);
  }
}
