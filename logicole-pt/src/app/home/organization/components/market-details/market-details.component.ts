import {Component, Input, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {MarketInfo} from '../../../../models/marketinfo.model';
import {Organization} from '@lc-app-models';
import {finalize, takeUntil} from 'rxjs/operators';
import {LoggerService, NotificationService} from '@lc-services/*';
import {UtilService} from '../../../../services/util.service';
import {OrganizationService} from '../../services/organization.service';
import {Subject} from 'rxjs';
import {NgForm} from '@angular/forms';

@Component({
  selector: 'lc-market-details',
  templateUrl: 'market-details.component.html'
})
export class MarketDetailsComponent implements OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  @Input() public showBackButton: boolean = true;

  public isEditMode: boolean;
  public confirmingDelete: boolean = false;
  public isLoading: boolean;
  public newMarketInfo: MarketInfo = new MarketInfo();
  public currentOrg: Organization;
  @ViewChild('marketAddUpdateForm', {static: true}) public marketAddUpdateForm: NgForm;

  constructor(public loggerService: LoggerService,
              public utilService: UtilService,
              private notificationService: NotificationService,
              public organizationService: OrganizationService,) {
  }

  public ngOnInit() {
    this.getCurrentUserOrg();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public goToDetailsEditMode(){
    this.isEditMode = true;
  }

  public cancelDetailsEdit(){
    this.isEditMode = false;
  }

  public getCurrentUserOrg(){
    this.currentOrg = this.organizationService.selectedOrganization;
    if(this.currentOrg && this.currentOrg.marketInfo) {
      let currentMarketInfo = this.currentOrg.marketInfo;
      this.newMarketInfo.isPatientCare = currentMarketInfo.isPatientCare;
      this.newMarketInfo.marketSize = currentMarketInfo.marketSize;
      this.newMarketInfo.meprsCode = currentMarketInfo.meprsCode;
      this.newMarketInfo.supportFacility = currentMarketInfo.supportFacility;
      this.newMarketInfo.areaOfResponsibility = currentMarketInfo.areaOfResponsibility;
    }
  }

  public addUpdateOrganizationMarketDetails(){
    this.isLoading = true;
    if (this.marketAddUpdateForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.marketAddUpdateForm));
      return;
    }
    this.organizationService.addUpdateOrganizationMarketInfo(this.currentOrg.id, this.newMarketInfo)
      .pipe(takeUntil(this.destroy$),
        finalize(() => this.isLoading = false))
      .subscribe(org => {
        this.currentOrg.marketInfo = org.marketInfo;
        this.isEditMode = false;
        this.notificationService.successMsg("Market Details Updated");
      });
  }

}
