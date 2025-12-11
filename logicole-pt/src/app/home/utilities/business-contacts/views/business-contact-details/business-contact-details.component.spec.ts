import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {BusinessContactDetailsComponent} from './business-contact-details.component';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService} from '@lc-logger-service';
import {CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA} from '@angular/core';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {BusinessContactsService} from '../../services/business-contacts.service';
import {LoginService, NotificationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {BusinessContactsApiService} from '../../services/business-contacts-api-service';
import {BusinessContactsApiServiceMock} from '../../services/business-contacts-api-service.mock';
import {BusinessContact} from '../../models/business-contact.model';
import {OrganizationRef} from '@lc-app-models';
import {BusinessContactsServiceMock} from '../../services/business-contacts.service.mock';
import {LoginServiceMock} from '../../../../../services/core/login.service.mock';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {PermissionService} from '../../../../../services/permission.service';
import {LcElementCheckerDirective} from '../../../../../directives/lc-element-checker.directive';

describe('BusinessContactDetailsComponent', () => {
  let component: BusinessContactDetailsComponent;
  let fixture: ComponentFixture<BusinessContactDetailsComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        PipesModule.forRoot()
      ],
      declarations: [
        BusinessContactDetailsComponent,
        LcElementCheckerDirective
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
      providers: [
        LoggerService,
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: BusinessContactsService, useClass: BusinessContactsServiceMock},
        {provide: BusinessContactsApiService, useClass: BusinessContactsApiServiceMock},
      ]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(BusinessContactDetailsComponent);
    component = fixture.componentInstance;
    component.businessContactsService.currentBusinessContact = new BusinessContact();
    component.businessContactsService.currentBusinessContact.scopeNodeRefs = [];
    const scopeRef: OrganizationRef = new OrganizationRef();
    scopeRef.name = 'scopedNode';
    component.businessContactsService.currentBusinessContact.scopeNodeRefs.push(scopeRef);
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      const options: any = {rules: {'label': {enabled: false}}};

      a11yTests(fixture.nativeElement, options)
        .then((results) => {
          expect(results.violations.length).toBe(0, `${prettyPrintA11Y(results.violations)}`);
        })
        .catch((error) => {
          loggerService.error(`${error}`);
        });
    }));
  });
});
