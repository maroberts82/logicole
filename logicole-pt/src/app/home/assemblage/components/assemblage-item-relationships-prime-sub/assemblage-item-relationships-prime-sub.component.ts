import {Component, EventEmitter, Input, OnChanges, OnDestroy, OnInit, Output, ViewChild} from '@angular/core';
import {AssemblageItem} from '../../models/assemblage-item.model';
import {ElementAssemblageConstants} from '../../constants/element-assemblage.constants';
import {Subject} from 'rxjs';
import {AssemblageApiService} from '../../services/assemblage-api.service';
import {finalize, takeUntil} from 'rxjs/operators';
import {NgForm} from '@angular/forms';
import {NotificationService} from '@lc-services/*';
import {AssemblageItemRef} from '../../models/assemblage-item-ref.model';
import {UtilService} from '../../../../services/util.service';
import {AssemblageService} from '../../services/assemblage.service';
import {PermissionService} from '../../../../services/permission.service';

@Component({
  selector: 'lc-item-relationships-prime-sub',
  templateUrl: './assemblage-item-relationships-prime-sub.component.html'
})
export class AssemblageItemRelationshipsPrimeSubComponent implements OnInit, OnChanges, OnDestroy {

  @Input() public assemblageItem: AssemblageItem = new AssemblageItem();

  @Output() public editingItem = new EventEmitter<boolean>();

  private SELECTED_ROW_CLASS = 'ag-row-selected';

  public minQuantityValue: number = 1;
  public maxQuantityValue: number = 9999999999;

  public selectedRightItems: Array<string> = [];
  public selectedLeftItems: Array<AssemblageItem> = [];
  public rightListForDisplay: Array<AssemblageItem> = [];
  public leftListForDisplay: Array<AssemblageItem> = [];

  public showPanel: boolean = true;
  public isDisabled: boolean = true;
  public allowEdit: boolean = false;
  public isEditing: boolean = false;
  public isSub: boolean = false;

  public primeItem: string;
  public editElement: string = ElementAssemblageConstants.ASSEMBLAGE_EDIT;
  public tableTitle = 'Substitute Items';
  public stringListSummary: string = '0 item(s).';

  private destroy$: Subject<boolean> = new Subject<boolean>();

  @ViewChild('assemblagePrimeSubForm') public assemblagePrimeSubForm: NgForm;

  constructor(public assemblageService: AssemblageService,
              private assemblageApiService: AssemblageApiService,
              private notificationService: NotificationService,
              private permissionService: PermissionService,
              private utilService: UtilService) {
  }

  public ngOnInit(): void {
    this.allowEdit = this.permissionService.checkElements(this.editElement);
  }

  public ngOnChanges() {
    this.isDisabled = true;
    this.setEditing(false);

    this.loadPrimeSubRecords();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public onEditPrimeSub() {
    this.isDisabled = false;
    this.getAvailablePrimeSubItems();
    this.setEditing(true);
    this.assemblageService.isEditingDisabled = true;
  }

  public onSavePrimeSub(): void {
    if (this.validateOnSave()) {
      this.assemblageApiService.savePrimeSubItems(this.leftListForDisplay.concat(this.rightListForDisplay))
        .pipe(takeUntil(this.destroy$))
        .subscribe(() => {
            this.notificationService.successMsg('Prime/Substitute relationships have been updated');
            this.assemblageItem.primeSubType = this.leftListForDisplay.length > 0 ? 'Prime' : '';
            this.setEditing(false);
            this.assemblageService.isEditingDisabled = false;
            this.isDisabled = true;
          }
        );
    }
  }

  public onCancelPrimeSub(): void {
    this.getCurrentSubItems();
    this.isDisabled = true;
    this.setEditing(false);
    this.assemblageService.isEditingDisabled = false;
  }

  public loadPrimeSubRecords(): void {
    if (!this.utilService.isNullOrUndefined(this.assemblageItem) && !this.utilService.isNullOrEmpty(this.assemblageItem.id)) {

      if (!this.utilService.isNullOrUndefined(this.assemblageItem.primeItemRef)) {
        this.isSub = !!(this.assemblageItem.primeItemRef && this.assemblageItem.primeItemRef.id);
      }

      if (!this.isSub) {
        this.getCurrentSubItems();
      } else {
        this.getPrimeItemForSub();
      }
    }
  }

  private setEditing(isEditing: boolean) {
    this.isEditing = isEditing;
    this.editingItem.emit(this.isEditing);
  }

  public moveSelectedToLeftList(): void {
    for (let i = this.selectedRightItems.length - 1; i >= 0; i--) {
      const listIndex = Number(this.selectedRightItems[i]);
      this.rightListForDisplay[listIndex].primeItemRef = new AssemblageItemRef();
      this.rightListForDisplay[listIndex].primeItemRef.id = this.assemblageItem.id;
      this.rightListForDisplay[listIndex].primeRatio = 1;
      this.rightListForDisplay[listIndex].subRatio = 1;
      this.leftListForDisplay.push(this.rightListForDisplay[listIndex]);
      this.rightListForDisplay.splice(listIndex, 1);
    }
    this.stringListSummary = this.leftListForDisplay.length + ' item(s)';
    this.selectedRightItems = [];
  }

  public moveSelectedToRightList(): void {
    for (let i = this.selectedLeftItems.length - 1; i >= 0; i--) {
      this.selectedLeftItems[i].primeItemRef = null;
      this.selectedLeftItems[i].primeRatio = null;
      this.selectedLeftItems[i].subRatio = null;
      this.rightListForDisplay.push(this.selectedLeftItems[i]);
      this.leftListForDisplay.splice(this.leftListForDisplay.indexOf(this.selectedLeftItems[i]), 1);
    }
    this.stringListSummary = this.leftListForDisplay.length + ' item(s)';
    this.selectedLeftItems = [];
  }

  public moveAllToLeftList(): void {
    this.rightListForDisplay.map(item => {
      item.primeItemRef = new AssemblageItemRef();
      item.primeItemRef.id = this.assemblageItem.id;
      item.primeRatio = 1;
      item.subRatio = 1;
      this.leftListForDisplay.push(item);
    });
    this.rightListForDisplay = [];
    this.stringListSummary = this.leftListForDisplay.length + ' item(s)';
  }

  public moveAllToRightList(): void {
    this.leftListForDisplay.map(item => {
      item.primeItemRef = null;
      item.primeRatio = null;
      item.subRatio = null;
      this.rightListForDisplay.push(item);
    });
    this.leftListForDisplay = [];
    this.stringListSummary = this.leftListForDisplay.length + ' item(s)';
  }

  public onClick() {
    this.showPanel = !this.showPanel;
  }

  public getAvailablePrimeSubItems() {
    this.assemblageApiService.getAvailablePrimeSubItems(this.assemblageItem.assemblageRef.id)
      .pipe(
        finalize(() => {
          // this.areResultsLoading = false;
        }),
        takeUntil(this.destroy$))
      .subscribe(response => {
          this.rightListForDisplay = response;
          const index = this.rightListForDisplay.findIndex(subItem => subItem.id === this.assemblageItem.id);
          this.rightListForDisplay.splice(index, 1);
        }
      );
  }

  public getCurrentSubItems() {
    this.assemblageApiService.getCurrentSubItems(this.assemblageItem.id)
      .pipe(
        finalize(() => {
          // this.areResultsLoading = false;
        }),
        takeUntil(this.destroy$))
      .subscribe(response => {
          this.leftListForDisplay = response;
          this.stringListSummary = this.leftListForDisplay.length + ' item(s)';
        }
      );
  }

  public getPrimeItemForSub() {
    this.assemblageApiService.getAssemblageItemById(this.assemblageItem.primeItemRef.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe(response => {
          this.primeItem = response.catalogRef.catalogItemIdentifier;
        }
      );
  }

  public getListBoxText(item: AssemblageItem): string {
    return item.catalogRef.catalogItemIdentifier + ' - ' + item.itemRef.shortItemDescription;
  }

  public trackActiveSectionSummary(index: number, assemblageItem: AssemblageItem) {
    return assemblageItem.id;
  }

  public clickRow(row: HTMLTableRowElement, assemblageItem: any): void {
    const classList = row.classList;
    if (classList.contains(this.SELECTED_ROW_CLASS)) {
      classList.remove(this.SELECTED_ROW_CLASS);
      const index = this.selectedLeftItems.indexOf(assemblageItem);
      this.selectedLeftItems.splice(index, 1);
    } else {
      classList.add(this.SELECTED_ROW_CLASS);
      this.selectedLeftItems.push(assemblageItem);
    }
  }

  private validateOnSave(): boolean {
    let primeSubValid = true;

    if (this.assemblagePrimeSubForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.assemblagePrimeSubForm));
      primeSubValid = false;
    }

    if (this.leftListForDisplay.length > 0) {
      this.leftListForDisplay.forEach(subAssemblage => {
        if (!this.utilService.isNullOrEmpty(subAssemblage.minimumQuantityAllowance) && subAssemblage.minimumQuantityAllowance > 0) {
          this.notificationService.errorMsg('Item ' + subAssemblage.catalogRef.catalogItemIdentifier + ' contains an Allowance Quantity therefore it may not be designated as a Substitute Item.');
          primeSubValid = false;
        }
      });


      if (this.utilService.isNullOrEmpty(this.assemblageItem.minimumQuantityAllowance) || this.assemblageItem.minimumQuantityAllowance === 0) {
        primeSubValid = false;
        this.notificationService.errorMsg('Item ' + this.assemblageItem.catalogRef.catalogItemIdentifier + ' must have an allowance quantity in order to have Substitute Items.');
      }
    }


    return primeSubValid;
  }
}
