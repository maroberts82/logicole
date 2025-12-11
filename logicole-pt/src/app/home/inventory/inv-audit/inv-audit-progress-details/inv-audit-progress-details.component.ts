import {Component, OnInit} from '@angular/core';
import {InvAuditsService} from '../services/inv-audits.service';
import {SidePanelService} from '../../../../services/side-panel.service';
import {RouteConstants} from '@lc-constants/*';
import {LoggerService, LoginService, NotificationService, StateNavigationService} from '@lc-services/*';
import {InvAudit} from '../models/inv-audit.model';
import { takeUntil } from 'rxjs/operators';
import { Subject } from 'rxjs';
import { CatalogSearchService } from 'app/home/order/catalog/catalog-search/services/catalog-search.service';
import { Offer } from 'app/home/order/catalog/catalog-search/models/offer.model';

@Component({
  selector: 'inv-audit-progress-details',
  templateUrl: './inv-audit-progress-details.component.html',
  styles: []
})
export class InvAuditProgressDetailsComponent implements OnInit {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  private componentName: string = 'Inventory Audit In-Progress Component';

  public invAudit: InvAudit;

  public addInventoryItem: boolean = false;
  public searchText: string = '';
  public catalogItems: Offer[] = [];
  public selectedItem: Offer = new Offer();
  public itemSearchText: string = '';

  public cancelReason: string = '';
  public message: string = '';

  constructor(private logger: LoggerService,
              public invAuditsService: InvAuditsService,
              private navigationService: StateNavigationService,
              public sidePanelService: SidePanelService,
              private notificationService: NotificationService,
              private loginService: LoginService,
              private catalogSearchService: CatalogSearchService) {
    this.logger.info('%s - Start', this.componentName);
  }

  public ngOnInit() {
    this.invAuditsService.selectedCountStorageArea = null;
    this.invAuditsService.refreshCountList();
  }

  public verifyInventoryCountForm() {
    let valid: boolean = true;

    for (let i = 0; i < this.invAuditsService.selectedCountList.length; i++) {
      if (this.invAuditsService.selectedCountList[i].countQuantity < 0) {
        this.message = 'All count quantities must be positive';
        valid = false;
        break;
      }
    }

    return valid;
  }
  public inventoryCountFormIsValid() {
    let isValid: boolean = true;
    if (!this.verifyInventoryCountForm()) {
      isValid = false;
      this.notificationService.warningMsg(this.message);
    }
    return isValid;
  }

  public printCountlist() {
    // todo
  }

  public addItem() {
    this.invAuditsService.addItemToCountList(this.selectedItem).then(result => {
      this.notificationService.successMsg('Item successfully added to Physical Inventory');
      this.invAuditsService.refreshCountList();
    });
  }

  public saveChanges() {
    if (this.inventoryCountFormIsValid()) {
      this.invAuditsService.saveCountListByAudit(this.invAuditsService.selectedCountList).then(result => {
        if (result.length === 0) {
          // check if there are any research items
          this.invAuditsService.getResearchListByAudit(this.invAuditsService.selectedAudit.id)
            .pipe(takeUntil(this.destroy$))
            .subscribe(researchList => {
            if (researchList.length > 0) {
              this.notificationService.successMsg('Physical Inventory Count List has been saved. All counts have been entered');
              this.navigationService.navigateTo(RouteConstants.INVENTORY_AUDIT_RESEARCH_DETAILS);
            } else {
              this.notificationService.successMsg('Physical Inventory Count List has been saved. All counts match!');
              this.navigationService.navigateTo(RouteConstants.INVENTORY_AUDIT_FINALIZE_DETAILS);
            }
          });
        } else {
          this.notificationService.successMsg('Physical Inventory Count List has been saved');
          this.invAuditsService.refreshCountList();
        }
      });
    }
  }

  public goBack() {
    this.navigationService.navigateTo(RouteConstants.INVENTORY_AUDIT);
  }

  public cancel(): void {
    if (this.cancelReason.length > 0) {
      this.invAuditsService.selectedAudit.cancelledReason = this.cancelReason;
      this.invAuditsService.cancelSchedule().then((result) => {
        this.notificationService.successMsg('Physical Inventory successfully canceled');
        this.navigationService.navigateTo(RouteConstants.INVENTORY_AUDIT_CANCELLED_DETAILS);
      }, (error) => {});
    } else {
      this.notificationService.warningMsg('Please enter the reason for cancelling');
    }
  }

  public resetItemAdd(): void {
    this.searchText = '';
    this.itemSearchText = '';
    this.catalogItems = [];
    this.selectedItem = new Offer();
  }

  public onSearch(): void {
    // TODO: remove this once profile node refs are finalized
    let siteId: string = 'W33DME';
    if (this.loginService.currentUser.profile.currentNodeRef.name !== null) {
      siteId = this.loginService.currentUser.profile.currentNodeRef.name;
    }

    this.catalogSearchService.textSearchOffer(siteId, this.searchText)
      .pipe(takeUntil(this.destroy$))
      .subscribe(result => {
      this.catalogItems = result;
      this.selectedItem = this.catalogItems[0];
    }, (error) => {});
  }

}
