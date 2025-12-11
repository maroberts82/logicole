import {AfterContentChecked, AfterContentInit, Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {CustodianService} from '../../services/custodian.service';
import {UtilService} from '../../../../../services/util.service';
import {CustodianEditComponent} from '../custodian-edit/custodian-edit.component';
import {CustodianViewComponent} from '../custodian-view/custodian-view.component';
import {CustodianInventoryEditComponent} from '../custodian-inventory-edit/custodian-inventory-edit.component';
import {CustodianInventoryViewComponent} from '../custodian-inventory-view/custodian-inventory-view.component';

@Component({
  selector: 'lc-custodian-tab-content',
  templateUrl: './custodian-tab-content.component.html'
})
export class CustodianTabContentComponent implements OnInit, OnDestroy, AfterContentChecked {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public custodianInformationCardCollapsed: boolean = false;
  public isEditingCustodian: boolean = false;
  public isEditingInventory: boolean = false;
  public cardFocusAction: string = '';

  @ViewChild(CustodianEditComponent, {static: false})
  private custodianEditComponent: CustodianEditComponent;
  @ViewChild(CustodianViewComponent, {static: false})
  private custodianViewComponent: CustodianViewComponent;
  @ViewChild(CustodianInventoryEditComponent, {static: false})
  private custodianInventoryEditComponent: CustodianInventoryEditComponent;
  @ViewChild(CustodianInventoryViewComponent, {static: false})
  private custodianInventoryViewComponent: CustodianInventoryViewComponent;

  constructor(public utilService: UtilService,
              public custodianService: CustodianService) { }

  public ngOnInit() {
    // this.setEdit(false);
    this.setInventoryEdit(false);
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public ngAfterContentChecked() {
    this.setCardButtonFocus(this.cardFocusAction);
  }

  private setCardButtonFocus(action: string = '') {
    if (this.custodianEditComponent && action === 'editCustodian') {
      this.cardFocusAction = null;
      this.custodianEditComponent.cancelButtonComponent.buttonElement.nativeElement.focus();
    }
    if (this.custodianViewComponent && action === 'viewCustodian') {
      this.cardFocusAction = null;
      this.custodianViewComponent.editButtonComponent.buttonElement.nativeElement.focus();
    }
    if (this.custodianInventoryEditComponent && action === 'editInventory') {
      this.cardFocusAction = null;
      this.custodianInventoryEditComponent.cancelButtonComponent.buttonElement.nativeElement.focus();
    }
    if (this.custodianInventoryViewComponent && action === 'viewInventory') {
      this.cardFocusAction = null;
      this.custodianInventoryViewComponent.editButtonComponent.buttonElement.nativeElement.focus();
    }
  }

  public setEdit(isEditing: boolean): void {
    this.cardFocusAction = (isEditing) ? 'editCustodian' : 'viewCustodian';
    this.isEditingCustodian = isEditing;
    this.custodianService.editingAnyComponent = isEditing;
  }

  public setInventoryEdit(isEditing: boolean): void {
    this.cardFocusAction = (isEditing) ? 'editInventory' : 'viewInventory';
    this.isEditingInventory = isEditing;
    this.custodianService.editingAnyComponent = isEditing;
  }
}
