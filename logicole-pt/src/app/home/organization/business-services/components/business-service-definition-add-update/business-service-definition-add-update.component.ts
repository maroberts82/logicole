import {Component, EventEmitter, OnDestroy, OnInit, Output, ViewChild} from '@angular/core';
import {BusinessServiceDefinitionService} from '../../services/business-service-definition.service';
import {RoleRef} from '@lc-app-models';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {RouteConstants} from '@lc-constants/*';
import {NgForm} from '@angular/forms';
import {UtilService} from '../../../../../services/util.service';
import {NotificationService} from '@lc-services/*';
import {RoleApiService} from '../../../../../services/role-api.service';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {BusinessServiceDefinition} from '../../../../../models/business-service-definition/business-service-definition.model';

@Component({
  selector: 'lc-business-service-definition-add-update',
  templateUrl: './business-service-definition-add-update.component.html',
  styles: []
})
export class BusinessServiceDefinitionAddUpdateComponent implements OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public headerText: string;

  public isNewService: boolean;

  public roleRefs: Array<RoleRef>;

  public businessServiceDefinition: BusinessServiceDefinition;

  public currentIndex = 0;

  @Output() public addUpdateCompleted = new EventEmitter();


  @ViewChild('businessServiceAddUpdateForm', {static: true}) public businessServiceAddUpdateForm: NgForm;


  constructor(public businessServiceDefinitionService: BusinessServiceDefinitionService,
              private stateNavigationService: StateNavigationService,
              private utilService: UtilService,
              private roleService: RoleApiService,
              private notificationService: NotificationService) {

  }

  public ngOnInit() {
    this.loadData();
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private loadData() {
    this.roleService.getAllRoleRefs().pipe(takeUntil(this.destroy$)).subscribe(roles => {
      this.roleRefs = roles;
    });
    this.businessServiceDefinition = this.businessServiceDefinitionService.setBusinessServiceDefinition();

    if (this.businessServiceDefinition.id) {
      // update
      this.headerText = `Update Business Service Definition`;
      this.isNewService = false;
    } else {
      // add new
      this.headerText = 'Add Business Service Definition';
      this.isNewService = true;
    }

  }

  public cancelAddBusinessService() {
    this.stateNavigationService.navigateTo(RouteConstants.BUSINESS_SERVICE_DEFINITION_MANAGEMENT).then(() => {
      this.businessServiceDefinitionService.selectedBusinessService = null;
      this.businessServiceDefinition = null;
    });
  }

  public saveBusinessService() {
    if (this.businessServiceAddUpdateForm.valid) {
      this.businessServiceDefinitionService.selectedBusinessService = this.utilService.deepCopy(this.businessServiceDefinition);
      if (this.businessServiceDefinition.id !== '') {
        this.businessServiceDefinitionService.updateBusinessServiceDefinition().pipe(takeUntil(this.destroy$)).subscribe(t => {
          this.notificationService.successMsg('Business Service Saved');
          this.stateNavigationService.navigateToState(RouteConstants.BUSINESS_SERVICE_DEFINITION_MANAGEMENT);
          this.businessServiceDefinitionService.refreshBusinessServiceDefinitions$.next(true);
        });
      } else {
        this.businessServiceDefinitionService.addBusinessService().pipe(takeUntil(this.destroy$)).subscribe(t => {
          this.stateNavigationService.navigateToState(RouteConstants.BUSINESS_SERVICE_DEFINITION_MANAGEMENT);
          this.businessServiceDefinitionService.refreshBusinessServiceDefinitions$.next(true);
        });
      }
    } else {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.businessServiceAddUpdateForm));
    }
   }

}
