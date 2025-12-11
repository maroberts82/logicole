import {Component, EventEmitter, Input, OnInit, Output, ViewChild} from '@angular/core';
import {Provider} from '../../../../models/provider.model';
import {ProviderService} from '../../../../services/provider.service';
import {LoggerService, LoginService, NotificationService, StateNavigationService} from '@lc-services/*';
import {NgForm} from '@angular/forms';
import {takeUntil, tap} from 'rxjs/operators';
import {Subject} from 'rxjs';
import {Organization, OrganizationRef} from '@lc-app-models';
import {OrganizationService} from '../../services/organization.service';
import {ConsumerScope} from '../../../../models/consumer-scope.model';
import {Consumer} from '../../../../models/consumer.model';
import {ProviderRef} from '../../../../models/provider-ref.model';
import {UtilService} from '../../../../services/util.service';
import {NamedData} from '../../../../models/named-data.model';
import {ProviderType} from '../../../../models/provider-type.model';


export enum EConsumerProviderWorkflow {
  NONE = 'None',
  EXISTING_PROVIDER = 'Existing',
  NEW_PROVIDER = 'New'
}

@Component({
  selector: 'lc-consumer-provider-workflow',
  templateUrl: './consumer-provider-workflow.component.html'
})
export class ConsumerProviderWorkflowComponent<T extends NamedData> implements OnInit {

  @Input()
  public isInnerComponent: boolean = false;

  // TODO if not using an existing extend your service from NamedData bind your service here
  @Input() public consumerService: NamedData;

  @Output()
  public supportedActivitiesEmitter: EventEmitter<Organization> = new EventEmitter<Organization>();

  private atOrganization: string = 'At and Below Organization';
  private belowOrganization: string = 'Below Organization Only';

  public providerType: ProviderType;

  public providerTypes: Array<ProviderType> = new Array<ProviderType>();

  public providerRefs: Array<ProviderRef> = new Array<ProviderRef>();

  public selectedProviderRef: ProviderRef;

  public provider: Provider = new Provider();

  public selectedOrganization: OrganizationRef;

  public scopes: Array<string> = new Array<string>();

  public consumer: Consumer = new Consumer();

  public organizationRefs: Array<OrganizationRef> = new Array<OrganizationRef>();
  public pathSelected: EConsumerProviderWorkflow = EConsumerProviderWorkflow.NONE;
  public pathSelections: Array<EConsumerProviderWorkflow> = [];
  public title: string = '';
  private providerServiceName: string = '';

  public newServiceSet: boolean = false;
  public headerDivClass: string = 'card-header lc-card-header';


  @ViewChild('providerForm', {static: true}) public providerForm: NgForm;
  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(public providerService: ProviderService,
              public organizationService: OrganizationService,
              private notificationService: NotificationService,
              private stateNavigationService: StateNavigationService,
              private loginService: LoginService,
              private utilService: UtilService,
              private loggerService: LoggerService) {
  }

  public ngOnInit(): void {
    this.providerServiceName = this.consumerService ? this.consumerService.name : '';

    this.title = `Support Activity`;

    this.headerDivClass = this.utilService.getHeaderDivClass(this.isInnerComponent);

    this.setPathSelections();
    this.loadOrganizations();
    this.loadProviderTypes();
    this.loadScopes();
  }

  public back() {
    this.stateNavigationService.back();
  }

  public setProviders(providerType: ProviderType) {
    this.providerService.getProviderRefsByType(providerType.value).pipe(takeUntil(this.destroy$)).subscribe(providers => {
      this.providerRefs = providers;
      this.selectedProviderRef = null;
    });
  }

  public setProviderType(providerType: ProviderType) {
    this.provider = new Provider();
    this.provider.type = providerType.value;

  }

  private saveProvider() {
    // todo check if consumer service is valid
    if (this.providerForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.providerForm));
    } else {
      if (this.consumerService.parameters) {
        this.provider.parameters = this.consumerService.parameters;
      } else {
        this.provider.parameters.push(this.consumerService.id);
      }
      this.providerService.saveProvider(this.provider).pipe(takeUntil(this.destroy$)).subscribe(p => {
        this.notificationService.successMsg(`Provider Saved ${p.name}`);
        this.consumer.providerRef = Provider.getRef(p.id, p.name, p.type, p.addContainerIdAsParameter);

        this.organizationService.addOrganizationConsumer(this.selectedOrganization.id, this.consumer)
          .pipe(takeUntil(this.destroy$))
          .subscribe(o => {
            this.notificationService.successMsg(`Consumer added to ${o.name}`);
            this.supportedActivitiesEmitter.emit(o);
        });
      });
    }

  }

  public saveProviderPointer() {

    if (this.newServiceSet && this.consumerService) {
      this.saveProvider();
    } else {
      if (this.providerForm.invalid) {
        this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.providerForm));
      } else {
        this.organizationService.addOrganizationConsumer(this.selectedOrganization.id, this.consumer).pipe(takeUntil(this.destroy$)).subscribe(o => {
          this.notificationService.successMsg(`Consumer added to ${o.name}`);
          this.supportedActivitiesEmitter.emit(o);
        });
      }
    }

  }

  public setProviderTypeData(providerType: ProviderType) {
    this.provider.type = providerType.value;
  }

  public setScope(value) {
    switch (value) {
      case 'At and Below Organization':
        this.consumer.scope = this.utilService.getEnumKey(ConsumerScope.AT_NODE, ConsumerScope);
        break;
      case 'Below Organization Only':
        this.consumer.scope = this.utilService.getEnumKey(ConsumerScope.BELOW_NODE, ConsumerScope);
        break;
      default:
        break;
    }
  }

  public isNewServiceSelected(value) {
    this.newServiceSet = value === EConsumerProviderWorkflow.NEW_PROVIDER;
  }


  private setPathSelections() {
    this.pathSelections.push(EConsumerProviderWorkflow.NONE);
    this.pathSelections.push(EConsumerProviderWorkflow.NEW_PROVIDER);
    this.pathSelections.push(EConsumerProviderWorkflow.EXISTING_PROVIDER);

  }


  private loadOrganizations() {
    this.organizationService.getCurrentUserScopedOrganizationRefs().pipe(tap((t) => {
      t.map(org => {
        org.name = org.name + ' ' + org.organizationIdentifier;
      });
    }), takeUntil(this.destroy$)).subscribe((data) => {
      this.organizationRefs = data;
      this.setCurrentUserNodeRef();
    });
  }

  private setCurrentUserNodeRef() {
    this.selectedOrganization = this.loginService.getCurrentUser().profile.currentNodeRef;

  }

  private loadProviderTypes() {
    this.providerService.getProviderTypes().pipe(takeUntil(this.destroy$)).subscribe(pt => {
      this.providerTypes = pt;
    });
  }

  private loadScopes() {
    this.scopes.push(this.atOrganization);
    this.scopes.push(this.belowOrganization);
  }

}
