import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {OrganizationRoleServicesManagementComponent} from './organization-role-services-management.component';
import {LoggerService} from '@lc-logger-service';
import {FormsModule} from '@angular/forms';
import {CommonComponentsModule} from '@lc-common-components';
import {HttpTestModule, NavigationTestModule} from '@lc-test-modules';
import {ToastrModule} from 'ngx-toastr';
import {PipesModule} from '../../../pipes/pipes.module';
import {BuyerService} from './buyer/services/buyer.service';
import {BuyerServiceMock} from './buyer/services/buyer.service.mock';
import {LoginService, MainNavService, NotificationService, StateNavigationService} from '@lc-services/*';
import {LoginServiceMock} from '../../../services/core/login.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {BreadcrumbService} from '../../../services/breadcrumb.service';
import {SellerService} from '../../order/seller/services/seller.service';
import {SellerMockService} from '../../order/seller/services/seller-mock.service';
import {NotificationServiceMock} from '../../../services/core/notification.service.mock';
import {StateNavigationServiceMock} from '../../../services/state-navigation.service.mock';
import {InventoryService} from '../../inventory/services/inventory.service';
import {InventoryServiceMock} from '../../inventory/services/inventory.service.mock';
import {InventoryApiService} from '../../inventory/services/inventory-api.service';
import {InventoryApiServiceMock} from '../../inventory/services/inventory-api.service.mock';
import {LocationService} from '../../inventory/services/location.service';
import {LocationServiceMock} from '../../inventory/services/location.service.mock';
import {LocationApiService} from '../../inventory/services/location-api.service';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {OrganizationService} from '../services/organization.service';
import {OrganizationServiceMock} from '../services/organization.service.mock';
import {OrganizationApiService} from '../services/organization-api.service';
import {OrganizationApiServiceMock} from '../services/organization-api.service.mock';
import {DirectivesModule} from '../../../directives/directives.module';

describe('OrganizationRoleServicesManagementComponent', () => {
  let component: OrganizationRoleServicesManagementComponent;
  let fixture: ComponentFixture<OrganizationRoleServicesManagementComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        DirectivesModule,
        HttpTestModule.forRoot(),
        NavigationTestModule.forRoot(),
        ToastrModule.forRoot(),
        CommonComponentsModule.forRoot(),
        FormsModule,
        BrowserAnimationsModule,
        PipesModule,
      ],
      declarations: [ OrganizationRoleServicesManagementComponent ],
      providers: [
        LoggerService,
        BreadcrumbService, MainNavService,
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: BuyerService, useClass: BuyerServiceMock},
        {provide: SellerService, useClass: SellerMockService},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: OrganizationService, useClass: OrganizationServiceMock},
        {provide: OrganizationApiService, useClass: OrganizationApiServiceMock},
        {provide: InventoryService, useClass: InventoryServiceMock},
        {provide: InventoryApiService, useClass: InventoryApiServiceMock},
        {provide: LocationService, useClass: LocationServiceMock},
        LocationApiService
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    })
      .compileComponents();

    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(OrganizationRoleServicesManagementComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      a11yTests(fixture.nativeElement)
        .then((results) => {
          expect(results.violations.length).toBe(0, `${prettyPrintA11Y(results.violations)}`);
        })
        .catch((error) => {
          loggerService.error(`${error}`);
        });
    }));
  });

});
