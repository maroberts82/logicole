import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {AssemblageHeaderComponent} from '../assemblage-header/assemblage-header.component';
import {AssemblageAdditionalDetailsComponent} from '../../components/assemblage-additional-details/assemblage-additional-details.component';
import {Assemblage} from '../../models/assemblage.model';
import {finalize, takeUntil} from 'rxjs/operators';
import {Transition} from '@uirouter/core';
import {AssemblageService} from '../../services/assemblage.service';
import {StateNavigationService} from '../../../../services/state-navigation.service';
import {Subject} from 'rxjs';
import {UtilService} from '../../../../services/util.service';
import {AssemblageLookupApiService} from '../../services/assemblage-lookup-api.service';
import {RouteAssemblageConstants} from '../../constants/route-assemblage.constants';
import {NotificationService, ProfileService} from '@lc-services/*';
import {AssemblageApiService} from '../../services/assemblage-api.service';

@Component({
  selector: 'lc-assemblage-details',
  templateUrl: './assemblage-details.component.html',
})
export class AssemblageDetailsComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();
  @ViewChild('assemblageHeaderDetails') public assemblageHeaderDetails: AssemblageHeaderComponent;
  @ViewChild('assemblageAdditionalDetailsComponent') public assemblageAdditionalDetailsComponent: AssemblageAdditionalDetailsComponent;

  private transitionParams: any;
  public assemblage: Assemblage;

  public isAssemblageTabActive: boolean = true;
  public isConfigurationTabActive: boolean = false;
  public isReplenishmentTabActive: boolean = false;

  constructor(public assemblageService: AssemblageService,
              private assemblageLookupApiService: AssemblageLookupApiService,
              private assemblageApiService: AssemblageApiService,
              private utilService: UtilService,
              private navigationService: StateNavigationService,
              public notificationService: NotificationService,
              private transition: Transition,
              public profileService: ProfileService) {
  }

  public ngOnInit() {
    this.transitionParams = this.transition.params();

    if (this.transitionParams && this.transitionParams.id) {
      this.loadAssemblage(this.transitionParams.id);
    } else {
      this.loadDetails();
    }

    if (this.transitionParams && this.transitionParams.activeTab) {
      this.switchTab(this.transitionParams.activeTab);
    }
  }

  private loadAssemblage(id: string): void {
    this.assemblageService.getAssemblageById(id)
      .pipe(
        takeUntil(this.destroy$)
      ).subscribe(assemblage => {
      this.assemblage = new Assemblage(assemblage);
    });
  }

  private loadDetails() {
    if (!this.assemblage && this.transitionParams.assemblage) {
      this.assemblage = new Assemblage(this.transitionParams.assemblage);
    }
  }

  public goBack() {
    this.assemblageService.isEditingDisabled = false;
    this.assemblageService.selectedAssemblage = new Assemblage();
    this.navigationService.navigateTo(RouteAssemblageConstants.ASSEMBLAGES);
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public scrollToTop() {
    window.scrollTo(0, 0);
  }

  public switchTab(tab: string) {
    if (this.assemblage) {
      this.loadAssemblage(this.assemblage.id);
    }
    if (tab === 'Assemblage') {
      this.setAssemblageTabActive();
    } else if (tab === 'Configuration') {
      this.setConfigurationTabActive();
    } else if (tab === 'Replenishment') {
      this.setReplenishmentTabActive();
    }
  }

  private setAssemblageTabActive() {
    this.isAssemblageTabActive = true;
    this.isReplenishmentTabActive = false;
    this.isConfigurationTabActive = false;
  }

  private setConfigurationTabActive() {
    this.isAssemblageTabActive = false;
    this.isReplenishmentTabActive = false;
    this.isConfigurationTabActive = true;
  }

  private setReplenishmentTabActive() {
    this.isAssemblageTabActive = false;
    this.isConfigurationTabActive = false;
    this.isReplenishmentTabActive = true;
  }

  public duplicateAssemblage() {
    this.assemblageHeaderDetails.isNew = true;
    this.assemblageHeaderDetails.isDuping = true;
    this.assemblageHeaderDetails.assemblageCopy = this.utilService.deepCopy(this.assemblage);
    this.assemblageHeaderDetails.assemblage.scope = 'LOG';
    this.assemblageHeaderDetails.assemblage.managed = 'LOG';
    this.assemblageHeaderDetails.assemblage.expenseCenter = null;
    this.assemblageHeaderDetails.assemblage.financeData = null;
    this.assemblageHeaderDetails.selectedExpenseCenter = null;
    this.assemblageHeaderDetails.expenseCenters = null;
    this.assemblageHeaderDetails.expenseCenterOptions = null;
    this.assemblageHeaderDetails.assemblage.customer = null;
    this.assemblageHeaderDetails.assemblage.customerNodeRef = null;
    this.assemblageHeaderDetails.setAssemblageInformation();
    this.assemblageHeaderDetails.numberRequired = 1;
  }

  public cancelDuplicateAssemblage(): void {
    this.assemblageHeaderDetails.isNew = false;
    this.assemblageHeaderDetails.isDuping = false;
    this.assemblageHeaderDetails.assemblage = this.assemblageHeaderDetails.assemblageCopy;
  }

  public saveDuplicateAssemblage() {
    if (this.isValid()) {
      this.assemblageHeaderDetails.assemblage.numberRequired = this.assemblageHeaderDetails.numberRequired.toString();
      this.assemblageHeaderDetails.assemblage.reportToJmar = this.assemblageHeaderDetails.reportToJmar ? 'Y' : 'N';
      this.assemblageService.addAssemblage(this.assemblageHeaderDetails.assemblage, this.assemblageHeaderDetails.buildControlNumbers, this.assemblageHeaderDetails.subAssemblages,
        this.assemblageHeaderDetails.assemblageLocations, this.assemblageService.allAssemblageItemSearchSummaries)
        .pipe(takeUntil(this.destroy$),
              finalize(() => {
                this.assemblageHeaderDetails.isNew = false;
                this.assemblageHeaderDetails.isDuping = false;
              }))
        .subscribe(createdAssemblage => {
          this.notificationService.successMsg('Assemblage ' + createdAssemblage.identifier +
            ' ' + createdAssemblage.increment + ' ' + createdAssemblage.instance + ' ' + createdAssemblage.subAssemblage + ' has been created');
          this.assemblageService.refreshAssemblageManagement$.next(true);
          this.assemblageApiService.getItemCountByAssemblageId(createdAssemblage.id)
            .pipe(takeUntil(this.destroy$))
            .subscribe(count => {
              createdAssemblage.itemCount = count;
            });
          this.assemblageApiService.getCriticalItemCountByAssemblageId(createdAssemblage.id)
            .pipe(takeUntil(this.destroy$))
            .subscribe(criticalCount => {
              createdAssemblage.criticalItemsCount = criticalCount;
            });
          this.assemblage = createdAssemblage;

        }, () => {
          this.notificationService.errorMsg('Assemblage ' + this.assemblage.identifier + ' could not be created');
        });
    }
  }

  private isValid() {
    let valid: boolean = false;
    if (this.assemblageHeaderDetails.assemblageHeaderForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.assemblageHeaderDetails.assemblageHeaderForm));
    } else {
      valid = true;
    }
    if (this.assemblageHeaderDetails.numberRequired == null || this.assemblageHeaderDetails.numberRequired === 0 ) {
      this.notificationService.errorMsg('Number Required must be equal to the number of Instances created.');
      valid = false;
    }
    return valid;
  }
}
