import {Component, EventEmitter, Input, OnChanges, OnDestroy, OnInit, Output, ViewChild} from '@angular/core';
import {AssemblageItem} from '../../models/assemblage-item.model';
import {TextValue} from '../../../../models/text-value.model';
import {finalize, takeUntil} from 'rxjs/operators';
import {RouteAssemblageConstants} from '../../constants/route-assemblage.constants';
import {NgForm} from '@angular/forms';
import {StateNavigationService} from '../../../../services/state-navigation.service';
import {LoginService, NotificationService} from '@lc-services/*';
import {UtilService} from '../../../../services/util.service';
import {AssemblageApiService} from '../../services/assemblage-api.service';
import {AssemblageService} from '../../services/assemblage.service';
import {AssemblageLookupApiService} from '../../services/assemblage-lookup-api.service';
import {CommingledCode} from '../../models/commingled-code.model';
import {CriticalCode} from '../../models/critical-code.model';
import {DeferredCode} from '../../models/deferred-code.model';
import {AssemblageRef} from '../../models/assemblage-ref.model';
import {Subject} from 'rxjs';
import {Assemblage} from '../../models/assemblage.model';
import {ElementAssemblageConstants} from '../../constants/element-assemblage.constants';
import {ItemService} from '../../../catalog/item-management/services/item.service';
import {CatalogSearchService} from '../../../order/catalog/catalog-search/services/catalog-search.service';
import {LcMessageBoxComponent} from '@lc-common-components';
import {MessageBoxConfiguration} from '@lc-app-models';
import {PermissionService} from '../../../../services/permission.service';

@Component({
  selector: 'lc-assemblage-item',
  templateUrl: './assemblage-item.component.html'
})
export class AssemblageItemComponent implements OnInit, OnChanges, OnDestroy {

  @Input() public isNew: boolean = false;
  @Input() public assemblage: Assemblage = new Assemblage();
  @Input() public assemblageItem: AssemblageItem;

  @Input() public commingledCodeOptions: TextValue[] = [];
  @Input() public criticalCodeOptions: TextValue[] = [];
  @Input() public deferredCodeOptions: TextValue[] = [];

  @Output() public editingItem = new EventEmitter<boolean>();
  @Output() public updatedItem = new EventEmitter<boolean>();

  public allowEdit: boolean = false;
  public isEditing: boolean = false;

  public minAllowQuantityValue: number = 0;
  public minQuantityValue: number = 1;
  public maxQuantityValue: number = 9999999999;

  public editElement: string = ElementAssemblageConstants.ASSEMBLAGE_EDIT;

  public originalSelectedItem: AssemblageItem;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public commingledCodeLookupMap: Map<String, String> = new Map<String, String>();
  public criticalCodeLookupMap: Map<String, String> = new Map<String, String>();
  public deferredCodeLookupMap: Map<String, String> = new Map<String, String>();

  public commingledCode: CommingledCode[];
  public criticalCode: CriticalCode[];
  public deferredCode: DeferredCode[];

  @ViewChild('assemblageItemForm') public assemblageItemForm: NgForm;

  @ViewChild('yesNoMessageBox', { static: true })
  public yesNoMessageBox: LcMessageBoxComponent;
  public yesNoMessageBoxConfig: MessageBoxConfiguration = {
    showYesNoButtons: true,
    showOkCancelButtons: false,
    showCloseButton: false
  };

  public confirmMessage: string;

  constructor(private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              private utilService: UtilService,
              private loginService: LoginService,
              private assemblageApiService: AssemblageApiService,
              public assemblageService: AssemblageService,
              private permissionService: PermissionService,
              private assemblageLookupApiService: AssemblageLookupApiService,
              public catalogSearchService: CatalogSearchService,
              private itemService: ItemService) {
  }

  public ngOnInit() {
    if (this.isNew) {
      this.loadCommingledCodes();
      this.loadCriticalCodes();
      this.loadDeferredCodes();
    }

    this.allowEdit = this.permissionService.checkElements(this.editElement);
  }

  public ngOnChanges() {
    this.setEditing(false);
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public yesNoMessageBoxButtonClicked(action: string): void {
    if (action === 'Yes') {
      this.assemblageApiService.deleteAssemblageItem(this.assemblageItem)
        .pipe(takeUntil(this.destroy$))
        .subscribe(() => {
          this.notificationService.successMsg('Assemblage Item ' + this.assemblageItem.itemRef.enterpriseProductIdentifier +
            ' has been deleted.');
          this.assemblageService.allAssemblageItemSearchSummaries.forEach(item => {
            if (item.id === this.assemblageItem.id) {
              this.assemblageService.allAssemblageItemSearchSummaries.pop();
            }
          });
          this.assemblageService.refreshAssemblageManagement$.next(true);
          this.navigationService.navigateToStateWithDataParameters(RouteAssemblageConstants.ASSEMBLAGE_DETAILS, {
            'assemblage': this.assemblage,
            'newAssemblage': false
          }, true);
          this.setEditing(false);
          this.assemblageService.isEditingDisabled = false;
        });
    }
  }

  public saveAssemblageItemClicked() {
    if (this.isEditing && this.assemblageItem.onHandQuantity === 0 &&
      this.assemblageItem.minimumQuantityAllowance === 0 &&
      this.assemblageItem.dueInQuantity === 0) {
      this.confirmMessage = 'This item will be deleted upon save because Allow Quantity, On Hand Quantity, and Due In Quantity are all set to 0. Do you wish to continue?';
      this.yesNoMessageBox.showDialog();
    } else {
      this.saveAssemblageItem();
    }
  }

  public saveAssemblageItem() {
    let assemblageItems = [];
    this.assemblageApiService.getAssemblageItemByAssemblageIdAndCustomerItemIdAndEnterpriseProductId(this.assemblage.id, this.assemblageItem.catalogRef.catalogItemIdentifier,
      this.assemblageItem.itemRef.enterpriseProductIdentifier)
      .pipe(
        finalize(() => {
        }),
        takeUntil(this.destroy$))
      .subscribe(response => {
          if (response) {
            assemblageItems = response;
          }
          if (this.isNew && assemblageItems.length > 0) {
            this.notificationService.errorMsg('Item already exists.');
          } else {
            if (this.isValid()) {
              if (this.isEditing) {
                this.assemblageService.updateAssemblageItem(this.assemblageItem)
                  .pipe(takeUntil(this.destroy$))
                  .subscribe(createdAssemblageItem => {
                    this.notificationService.successMsg('Assemblage Item ' + createdAssemblageItem.itemRef.enterpriseProductIdentifier +
                      ' has been updated');
                    this.assemblageService.refreshAssemblageManagement$.next(true);
                    this.updatedItem.emit(true);
                    this.setEditing(false);
                    this.assemblageService.isEditingDisabled = false;
                  }, () => {
                    this.notificationService.errorMsg('Assemblage Item ' + this.assemblageItem.itemRef.enterpriseProductIdentifier + ' could not be updated.');
                  });
              } else {
                this.assemblageItem.assemblageRef = this.getAssemblageRef();
                this.assemblageService.addAssemblageItem(this.assemblageItem)
                  .pipe(takeUntil(this.destroy$))
                  .subscribe(createdAssemblageItem => {
                    this.notificationService.successMsg('Assemblage Item ' + createdAssemblageItem.itemRef.enterpriseProductIdentifier +
                      ' has been added');
                    this.assemblageService.refreshAssemblageManagement$.next(true);
                    this.navigationService.navigateToStateWithDataParameters(RouteAssemblageConstants.ASSEMBLAGE_DETAILS, {
                      'assemblage': this.assemblage,
                      'newAssemblage': false
                    });

                  }, () => {
                    this.notificationService.errorMsg('Assemblage Item ' + this.assemblageItem.itemRef.enterpriseProductIdentifier + ' could not be added.');
                  });
              }
            }
          }
        }
      );
  }

  public editAssemblageItem() {
    this.loadCommingledCodes();
    this.loadCriticalCodes();
    this.loadDeferredCodes();
    this.setEditing(true);
    this.assemblageService.isEditingDisabled = true;
    this.originalSelectedItem = this.utilService.deepCopy(this.assemblageItem);
  }

  private isValid() {
    let valid: boolean = true;

    if (this.assemblageItemForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.assemblageItemForm));
      valid = false;
    }
    if (this.assemblageItem.minimumQuantityAllowance.toString().length === 0 || (this.assemblageItem.minimumQuantityAllowance === 0 && this.isNew)) {
      this.notificationService.errorMsg('Allow Quantity is required.');
      valid = false;
    } else {
      if (this.assemblageItem.minimumQuantityAllowance > 0 && (this.assemblageItem.primeItemRef && !this.utilService.isNullOrEmpty(this.assemblageItem.primeItemRef.id))) {
        this.notificationService.errorMsg('Allow Quantity greater than 0 is not allowed for Substitute Items.');
        valid = false;
      }

      if (this.assemblageItem.minimumQuantityAllowance === 0 && this.assemblageItem.primeSubType === 'Prime') {
        this.notificationService.errorMsg('Allowance Quantity must be greater than 0 for Prime Items.');
        valid = false;
      }
    }
    if (this.assemblageItem.isCommingled) {
      if (this.assemblageItem.commingledRef.commingledCode.length === 0) {
        this.notificationService.errorMsg('Commingled Code is required.');
        valid = false;
      }
      if (this.assemblageItem.commingledQuantity.toString().length === 0) {
        this.notificationService.errorMsg('Commingled Quantity is required.');
        valid = false;
      }
    }
    if (this.assemblageItem.isCritical) {
      if (this.assemblageItem.criticalRef.criticalCode.length === 0) {
        this.notificationService.errorMsg('Critical Code is required.');
        valid = false;
      }
      if (this.assemblageItem.criticalQuantity.toString().length === 0) {
        this.notificationService.errorMsg('Critical Quantity is required.');
        valid = false;
      }
    }
    if (this.assemblageItem.isDeferred) {
      if (this.assemblageItem.deferredRef.deferredCode.length === 0) {
        this.notificationService.errorMsg('Deferred Code is required.');
        valid = false;
      }
      if (this.assemblageItem.deferredQuantity.toString().length === 0) {
        this.notificationService.errorMsg('Deferred Quantity is required.');
        valid = false;
      }
    }
    if (+this.assemblageItem.commingledQuantity > +this.assemblageItem.minimumQuantityAllowance) {
      this.notificationService.errorMsg('Invalid Commingled Quantity. Commingled Quantity cannot be greater than Allow Quantity.');
      valid = false;
    }
    if (+this.assemblageItem.criticalQuantity > +this.assemblageItem.minimumQuantityAllowance) {
      this.notificationService.errorMsg('Invalid Critical Quantity. Critical Quantity cannot be greater than Allow Quantity.');
      valid = false;
    }
    if (+this.assemblageItem.deferredQuantity > +this.assemblageItem.minimumQuantityAllowance) {
      this.notificationService.errorMsg('Invalid Deferred Quantity. Deferred Quantity cannot be greater than Allow Quantity.');
      valid = false;
    }
    if ((+this.assemblageItem.deferredQuantity + +this.assemblageItem.criticalQuantity) > +this.assemblageItem.minimumQuantityAllowance) {
      this.notificationService.errorMsg('Invalid Quantities. Sum of Deferred Quantity and Critical Quantity cannot be greater than Allow Quantity.');
      valid = false;
    }
    return valid;
  }

  public cancelAssemblageItem(): void {
    if (this.isNew) {
      this.navigationService.navigateToStateWithDataParameters(RouteAssemblageConstants.ASSEMBLAGE_DETAILS, {
        'assemblage': this.assemblage,
        'newAssemblage': false
      });
    } else if (this.isEditing) {
      this.setEditing(false);
      this.assemblageService.isEditingDisabled = false;
      this.assemblageItem = this.originalSelectedItem;
    }
  }

  public onCommingledIndicatorChange() {
    if (!this.assemblageItem.isCommingled) {
      this.assemblageItem.commingledRef.commingledCode = null;
      this.assemblageItem.commingledQuantity = null;
      this.assemblageItem.commingledNote = null;
    }
  }

  public onDeferredIndicatorChange() {
    if (!this.assemblageItem.isDeferred) {
      this.assemblageItem.deferredRef.deferredCode = null;
      this.assemblageItem.deferredQuantity = null;
      this.assemblageItem.deferredNote = null;
    }
  }

  public onCriticalIndicatorChange() {
    if (!this.assemblageItem.isCritical) {
      this.assemblageItem.criticalRef.criticalCode = null;
      this.assemblageItem.criticalQuantity = null;
      this.assemblageItem.criticalNote = null;
    }
  }

  public loadCommingledCodes() {
    this.assemblageLookupApiService.getCommingledCodes()
      .pipe(takeUntil(this.destroy$))
      .subscribe((commingledCode: Array<CommingledCode>) => {
        if (commingledCode) {
          this.commingledCode = this.utilService.sortByName(commingledCode, 'code');
          this.commingledCodeOptions = this.commingledCode.map(cc => {
            this.commingledCodeLookupMap.set(cc.code, cc.description);
            return {
              text: cc.code + ' - ' + cc.description,
              value: cc.code
            };
          });
        }
      });
  }

  public loadCriticalCodes() {
    this.assemblageLookupApiService.getCriticalCodes()
      .pipe(takeUntil(this.destroy$))
      .subscribe((criticalCode: Array<CriticalCode>) => {
        if (criticalCode) {
          this.criticalCode = this.utilService.sortByName(criticalCode, 'code');
          this.criticalCodeOptions = this.criticalCode.map(cc => {
            this.criticalCodeLookupMap.set(cc.code, cc.description);
            return {
              text: cc.code + ' - ' + cc.description,
              value: cc.code
            };
          });
        }
      });
  }

  public loadDeferredCodes() {
    this.assemblageLookupApiService.getDeferredCodes()
      .pipe(takeUntil(this.destroy$))
      .subscribe((deferredCode: Array<DeferredCode>) => {
        if (deferredCode) {
          this.deferredCode = this.utilService.sortByName(deferredCode, 'code');
          this.deferredCodeOptions = this.deferredCode.map(dc => {
            this.deferredCodeLookupMap.set(dc.code, dc.description);
            return {
              text: dc.code + ' - ' + dc.description,
              value: dc.code
            };
          });
        }
      });
  }

  public getAssemblageRef() {
    const assemblageRef = new AssemblageRef();
    assemblageRef.id = this.assemblage.id;
    assemblageRef.identifier = this.assemblage.identifier;
    assemblageRef.increment = this.assemblage.increment;
    assemblageRef.subAssemblage = this.assemblage.subAssemblage;
    assemblageRef.instance = this.assemblage.instance;
    assemblageRef.description = this.assemblage.description;
    assemblageRef.buildControlNumber = this.assemblage.buildControlNumber;
    assemblageRef.associatedOrganizationRef = this.assemblage.associatedOrganizationRef;
    assemblageRef.managedByNodeRef = this.assemblage.managedByNodeRef;
    assemblageRef.customerNodeRef = this.assemblage.customerNodeRef;
    assemblageRef.displayAssociatedOrganization = this.assemblage.displayAssociatedOrganization;
    assemblageRef.externalReferenceNumber = this.assemblage.externalReferenceNumber;
    return assemblageRef;
  }

  private setEditing(isEditing: boolean) {
    this.isEditing = isEditing;
    this.editingItem.emit(this.isEditing);
  }

  public goToCatalogItemDetails(item: AssemblageItem) {
    this.itemService.getItemDetails(item.itemRef.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe((result) => {
        this.catalogSearchService.setSelectedItem(result);
        this.navigationService.navigateToStateWithDataParameters(RouteAssemblageConstants.ASSEMBLAGE_CATALOG_ITEM_DETAILS, {
          'display': true
        });
      });
  }
}
