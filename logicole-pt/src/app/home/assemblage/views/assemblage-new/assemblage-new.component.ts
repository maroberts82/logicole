import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {StateNavigationService} from '../../../../services/state-navigation.service';
import {Subject} from 'rxjs';
import {LoggerService, NotificationService} from '../../../../services/core';
import {UtilService} from '../../../../services/util.service';
import {AssemblageService} from '../../services/assemblage.service';
import {RouteAssemblageConstants} from '../../constants/route-assemblage.constants';
import {Assemblage} from '../../models/assemblage.model';
import {AssemblageHeaderComponent} from '../assemblage-header/assemblage-header.component';
import {AssemblageAdditionalDetailsComponent} from '../../components/assemblage-additional-details/assemblage-additional-details.component';
import {takeUntil} from 'rxjs/operators';
import {AssemblageItem} from '../../models/assemblage-item.model';

@Component({
  selector: 'lc-assemblage-new',
  templateUrl: './assemblage-new.component.html'
})
export class AssemblageNewComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();
  @ViewChild('assemblageHeaderDetails') public assemblageHeaderDetails: AssemblageHeaderComponent;
  @ViewChild('assemblageAdditionalDetails') public assemblageAdditionalDetails: AssemblageAdditionalDetailsComponent;
  public assemblage: Assemblage = new Assemblage();

  constructor(private logger: LoggerService,
              public notificationService: NotificationService,
              private navigationService: StateNavigationService,
              public utilService: UtilService,
              public assemblageService: AssemblageService) {
  }

  public ngOnInit() {
    this.assemblage = this.assemblageService.selectedAssemblage;
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public cancelNewAssemblage(): void {
    this.assemblageService.selectedAssemblage = new Assemblage();
    this.navigationService.navigateTo(RouteAssemblageConstants.ASSEMBLAGES);
  }

  public saveNewAssemblage() {
    if (this.isValid()) {
      this.assemblage.numberRequired = this.assemblageHeaderDetails.numberRequired.toString();
      this.assemblage.reportToJmar = this.assemblageHeaderDetails.reportToJmar ? 'Y' : 'N';
      this.assemblageService.addAssemblage(this.assemblage, this.assemblageHeaderDetails.buildControlNumbers, this.assemblageHeaderDetails.subAssemblages,
        this.assemblageHeaderDetails.assemblageLocations, new Array<AssemblageItem>())
        .pipe(takeUntil(this.destroy$))
        .subscribe(createdAssemblage => {
          this.notificationService.successMsg('Assemblage ' + createdAssemblage.identifier +
            ' ' + createdAssemblage.increment + ' ' + createdAssemblage.instance + ' ' + createdAssemblage.subAssemblage + ' has been created');
          this.assemblageService.refreshAssemblageManagement$.next(true);
          this.navigationService.navigateToStateWithDataParameters(RouteAssemblageConstants.ASSEMBLAGE_DETAILS, {
            'id': null,
            'assemblage': createdAssemblage,
          });

        }, error => {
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
