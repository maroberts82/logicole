import {Component, EventEmitter, OnDestroy, OnInit, Output, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {Custodian} from '../../models/custodian.model';
import {NgForm} from '@angular/forms';
import {CustodianApiService} from '../../services/custodian-api.service';
import {CustodianService} from '../../services/custodian.service';
import {UtilService} from '../../../../../services/util.service';
import {NotificationService} from '@lc-services/*';
import {takeUntil} from 'rxjs/operators';
import {LcButtonComponent} from '@lc-common-components';

@Component({
  selector: 'lc-custodian-inventory-edit',
  templateUrl: './custodian-inventory-edit.component.html'
})
export class CustodianInventoryEditComponent implements OnInit, OnDestroy {
  @Output() public editChange: EventEmitter<boolean> = new EventEmitter<boolean>();

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public collapsed: boolean = false;
  public hasAccountableEquipment: boolean = false;
  public isLoadingLastInventoryMethods: boolean = false;

  public lastInventoryMethod: string[] = [];
  public lastInventoryMethodOptions: string[] = [];

  public custodianCopy: Custodian;

  @ViewChild('editInventoryInformationForm') public editInventoryInformationForm: NgForm;

  @ViewChild('cancelButtonComponent', { static: false }) public cancelButtonComponent: LcButtonComponent;
  @ViewChild('saveButtonComponent', { static: false }) public saveButtonComponent: LcButtonComponent;

  constructor(private custodianApiService: CustodianApiService,
              public custodianService: CustodianService,
              public utilService: UtilService,
              private notificationService: NotificationService) { }

  public ngOnInit() {
    this.setCustodianCopy();
    this.doesCustomerHaveAccountableEquipment();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public onCancelInventoryEdit() {
    this.setCustodianCopy();
    this.editChange.emit(false);
  }

  public onSaveInventoryInformation(): void {
    if (this.editInventoryInformationForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.editInventoryInformationForm));
    } else {
      this.custodianService.saveInventoryInformation(this.custodianCopy.id, this.custodianCopy.nextInventoryDate)
        .pipe(
          takeUntil(this.destroy$),
        ).subscribe((custodian: Custodian) => {
        if (custodian) {
          this.notificationService.successMsg('Inventory Information saved');
          this.custodianService.currentCustodianRecord = custodian;
          this.editChange.emit(false);
        }
      });
    }
  }

  private doesCustomerHaveAccountableEquipment(): void {
    this.custodianApiService.doesCustomerHaveAccountableEquipment(this.custodianCopy.customerRef.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe((hasAccountableEquipment) => {
        if (hasAccountableEquipment) {
          this.hasAccountableEquipment = true;
        } else {
          this.hasAccountableEquipment = false;
        }
      });
  }

  private setCustodianCopy(): void {
    this.custodianCopy = this.utilService.deepCopy(this.custodianService.currentCustodianRecord);
  }
}
