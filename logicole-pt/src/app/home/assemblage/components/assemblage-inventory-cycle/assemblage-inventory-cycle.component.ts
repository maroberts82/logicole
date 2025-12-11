import {Component, Input, OnDestroy, OnInit, ViewChild, AfterContentChecked} from '@angular/core';
import {NgForm} from '@angular/forms';
import {Assemblage} from '../../models/assemblage.model';
import {Subject} from 'rxjs';
import {ElementAssemblageConstants} from '../../constants/element-assemblage.constants';
import {UtilService} from '../../../../services/util.service';
import {takeUntil} from 'rxjs/operators';
import {NotificationService} from '@lc-services/*';
import {AssemblageApiService} from '../../services/assemblage-api.service';
import {Inventory} from '../../models/inventory.model';
import {AssemblageInventoryCycleService} from '../../services/assemblage-inventory-cycle.service';
import {PermissionService} from '../../../../services/permission.service';
import {AssemblageService} from '../../services/assemblage.service';

@Component({
  selector: 'lc-assemblage-inventory-cycle',
  templateUrl: './assemblage-inventory-cycle.component.html'
})
export class AssemblageInventoryCycleComponent implements OnInit, OnDestroy, AfterContentChecked {

  @ViewChild('inventoryCycleForm') public inventoryCycleForm: NgForm;

  @Input() public assemblage: Assemblage;

  public isEditing: boolean = false;
  public allowEdit: boolean = false;

  public editElement: string = ElementAssemblageConstants.ASSEMBLAGE_EDIT;

  public originalInventory: Inventory;
  public today: Date;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private utilService: UtilService,
              private notificationService: NotificationService,
              private permissionService: PermissionService,
              public assemblageService: AssemblageService,
              public assemblageApiService: AssemblageApiService,
              public assemblageInventoryCycleService: AssemblageInventoryCycleService) { }

  public ngOnInit(): void {

    if (!this.assemblage) {
      this.assemblage = new Assemblage();
    }

    if (!this.assemblage.inventory) {
      this.assemblage.inventory = new Inventory();
    }

    if (this.permissionService.checkElements(ElementAssemblageConstants.ASSEMBLAGE_EDIT)) {
      this.allowEdit = true;
    }

    this.today = new Date();
  }

  public ngAfterContentChecked(): void {
    if (!this.assemblage.inventory.subAssemblageCount) {
      this.setSubAssemblageCount();
    }
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public onEdit() {
    this.isEditing = true;
    this.assemblageService.isEditingDisabled = true;

    if (this.assemblage) {
      this.originalInventory = this.utilService.deepCopy(this.assemblage.inventory);
    }
  }

  public onSave(): void {

    this.assemblageApiService.updateInventoryCycle(this.assemblage)
      .pipe(takeUntil(this.destroy$))
      .subscribe(
        () => {
          this.notificationService.successMsg('Inventory Cycle has been updated');
          this.isEditing = false;
          this.assemblageService.isEditingDisabled = false;
        },
        () => { this.notificationService.errorMsg('Inventory Cycle could not be updated.'); }
      );
  }

  public onCancel(): void {
    this.isEditing = false;
    this.assemblageService.isEditingDisabled = false;
    this.assemblage.inventory = this.originalInventory;
  }

  public calculateNextInventoryDue(): void {
    if (this.assemblage.inventory.cycle && this.assemblage.inventory.lastDate) {
      this.assemblage.inventory.nextDate =
        this.assemblageInventoryCycleService.calculateNextInventoryDue(this.assemblage.inventory.cycle, this.assemblage.inventory.lastDate);
    }
  }

  private setSubAssemblageCount(): void {

    if (this.assemblage) {
      this.assemblageApiService.getSubAssemblageCount(this.assemblage.identifier, this.assemblage.increment, this.assemblage.instance)
        .pipe(takeUntil(this.destroy$))
        .subscribe((count: number) => {
          if (count && this.assemblage.inventory) {
            this.assemblage.inventory.subAssemblageCount = count;
          }
        });
    }
  }
}
