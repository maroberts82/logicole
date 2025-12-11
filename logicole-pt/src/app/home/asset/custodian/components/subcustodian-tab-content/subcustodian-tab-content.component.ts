import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {CustodianService} from '../../services/custodian.service';
import {UtilService} from '../../../../../services/util.service';
import {ElementCustodianConstants} from '../../constants/element-custodian.constants';
import {PermissionService} from '../../../../../services/permission.service';
import {Custodian} from '../../models/custodian.model';
import {SubcustodianDetailsComponent} from '../subcustodian-details/subcustodian-details.component';
import {LcExpandCollapseComponent} from '../../../../../common-components/lc-expand-collapse/lc-expand-collapse.component';

@Component({
  selector: 'lc-subcustodian-tab-content',
  templateUrl: './subcustodian-tab-content.component.html'
})
export class SubcustodianTabContentComponent implements OnInit, OnDestroy {
  @ViewChild('subcustodianDetails')
  public subcustodianDetails: SubcustodianDetailsComponent;
  @ViewChild('subcustodianSection')
  public subcustodianSection: LcExpandCollapseComponent;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public isDataLoaded: boolean = false;
  public subcustodianCardCollapsed: boolean = false;
  public displaySubcustodianDetails: boolean = false;
  public canEditCustodians: boolean = false;
  public isEditingSubcustodian: boolean = false;

  constructor(public custodianService: CustodianService,
              private permissionService: PermissionService,
              public utilService: UtilService) { }

  public ngOnInit() {
    this.subscribeToSubcustodianUpdate();
    this.canEditCustodians = this.permissionService.checkElements(ElementCustodianConstants.ASSET_CUSTODIAN_EDIT);
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public subscribeToSubcustodianUpdate() {
    this.utilService.subscribeToRefresh(this.destroy$,
      this.custodianService.refreshSubcustodianList$,
      this.onCancel.bind(this));
  }

  public setEditAndDisplay(isEditing: boolean): void {
    this.setEdit(isEditing);
    this.displaySubcustodianDetails = isEditing;
  }

  public setCollapse(collapsed: boolean): void {
    this.subcustodianCardCollapsed = collapsed;
    this.subcustodianSection.collapsed = false;
  }

  public setEdit(isEditing: boolean): void {
    this.isEditingSubcustodian = isEditing;
    this.custodianService.editingAnyComponent = isEditing;
  }

  public loadData(): void {
    this.isDataLoaded = true;
  }

  public onAddNew() {
    this.setCollapse(false);
    this.custodianService.currentSubcustodianRecord = new Custodian();
    this.setEditAndDisplay(true);
  }

  public onSave(): void {
    this.setCollapse(false);
    if (this.utilService.isStringNullOrEmpty(this.custodianService.currentSubcustodianRecord.id)) {
      this.subcustodianDetails.onAdd();
    } else {
      this.subcustodianDetails.onSave();
    }
  }

  public onEdit() {
    this.setCollapse(false);
    this.setEdit(true);
  }

  public onCancel() {
    this.setCollapse(false);
    this.displaySubcustodianDetails = false;
    if (this.custodianService.editingAnyComponent && this.isEditingSubcustodian) {
      this.setEdit(false);
    }
  }

  public onRemove() {
    this.subcustodianDetails.onRemove();
  }
}
