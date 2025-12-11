import {Component, OnInit, ViewChild} from '@angular/core';
import {OrganizationService} from '../../services/organization.service';
import {ConsumerScope} from '../../../../models/consumer-scope.model';
import {Organization} from '@lc-app-models';
import {StateNavigationService} from '../../../../services/state-navigation.service';
import {RouteConstants} from '@lc-constants/*';
import {ProviderService} from '../../../../services/provider.service';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {LoggerService} from '@lc-logger-service';
import {NgForm} from '@angular/forms';
import {UtilService} from '../../../../services/util.service';
import {NotificationService} from '@lc-services/*';
import {Transition} from '@uirouter/core';
import {Provider} from '../../../../models/provider.model';

@Component({
  selector: 'lc-add-update-consumer',
  templateUrl: './add-update-consumer.component.html',
  styles: []
})
export class AddUpdateConsumerComponent implements OnInit {

  @ViewChild('consumerAddUpdateForm', {static: true}) public consumerAddUpdateForm: NgForm;
  public scopes = Object.keys(ConsumerScope);
  public selectedOrganization: Organization;
  public editOrganization: Organization;
  public headerText: string;
  public providers: Array<Provider> = [];
  private destroy$: Subject<boolean> = new Subject<boolean>();
  private isNewConsumer: boolean = false;
  private currentConsumerIndex: number = -1;

  constructor(public organizationService: OrganizationService,
              private navigationService: StateNavigationService,
              public providerService: ProviderService,
              private loggerService: LoggerService,
              private utilService: UtilService,
              private transition: Transition,
              private notificationService: NotificationService) {



  }

  public get providerOrganizationDisplayText() {
    if (this.organizationService.selectedConsumer.pointerNodeRef) {
      return this.organizationService.selectedConsumer.pointerNodeRef.name;
    } else {
      return 'External Organization Not Assigned';
    }

  }

  public ngOnInit() {
    if (this.transition.params() && this.transition.params().consumerIndex) {
      this.currentConsumerIndex = this.transition.params().consumerIndex;
    }
    this.setProviderSelections();
    this.selectedOrganization = this.organizationService.getSelectedOrganization();
    this.editOrganization = this.organizationService.getSelectedOrganization();
    this.isNewConsumer = (this.organizationService.selectedConsumer
      && (this.organizationService.selectedConsumer.providerRef === null
        || this.organizationService.selectedConsumer.providerRef === undefined));
    this.setHeaderText();
  }

  public cancelAddConsumer() {
    // clear form
    this.selectedOrganization = null;
    this.organizationService.currentUserOrganizationId = this.editOrganization.id;
    this.navigationService.navigateToState(RouteConstants.ORGANIZATION_MANAGEMENT, true);


  }

  public saveConsumer() {
    if (this.consumerAddUpdateForm.valid) {
      if (this.isNewConsumer) {
        if (this.selectedOrganization.consumers === null) {
          this.selectedOrganization.consumers = [];
        }
        this.selectedOrganization.consumers.push(this.organizationService.selectedConsumer);
      } else {
        const index = this.selectedOrganization.consumers.findIndex(t => t.providerRef.id === this.organizationService.selectedConsumer.providerRef.id);
        this.selectedOrganization.consumers.splice(index, 1, this.organizationService.selectedConsumer);
      }
      if (this.organizationService.selectedConsumer.providerRef.addContainerIdAsParameter) { // add the current org ref id as first parameter
        if (!this.organizationService.selectedConsumer.providerRef.referenceParameters) {
          this.organizationService.selectedConsumer.providerRef.referenceParameters = new Array<string>();
        }
        this.organizationService.selectedConsumer.providerRef.referenceParameters.unshift(this.selectedOrganization.id);
      }

      this.organizationService.saveOrganization(this.selectedOrganization)
        .pipe(takeUntil(this.destroy$))
        .subscribe(data => {
          this.organizationService.setSelectedOrganization(this.selectedOrganization);
          this.navigationService.navigateToState(RouteConstants.ORGANIZATION_MANAGEMENT);
        });


    } else {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.consumerAddUpdateForm));


    }

  }

  public setProviderRef(provider: Provider) {
    if (provider) {
      this.organizationService.selectedConsumer.providerRef = Provider.getRef(provider.id, provider.name, provider.type, provider.addContainerIdAsParameter);
    }

  }

  public onOrgFound($event) {
    const orgFoundId = $event;
    if (orgFoundId) {
      this.organizationService.getOrganization(orgFoundId)
        .pipe(takeUntil(this.destroy$))
        .subscribe(org => {
          this.organizationService.selectedConsumer.pointerNodeRef = Organization.getRef(org.id, org.name, org.organizationIdentifier, org.ancestry);
        });
    }
  }

  public removeAssignedOrganization() {
    this.organizationService.selectedConsumer.pointerNodeRef = null;
  }

  public hasOrgRefAssigned() {
    return this.organizationService.selectedConsumer.pointerNodeRef !== null;
  }

  private setHeaderText() {
    if (this.organizationService.selectedConsumer && this.organizationService.selectedConsumer.providerRef === null) {
      this.headerText = 'Add a Consumer';
    } else {
      this.headerText = 'Update Consumer';
    }
  }

  private setProviderSelections() {
    this.providerService.getAllProviders().pipe(takeUntil(this.destroy$)).subscribe(data => {
      this.providers = data;
    });

  }


}
