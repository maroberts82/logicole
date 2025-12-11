import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';

import {SellerDetailsComponent} from './seller-details.component';
import {FormsModule} from '@angular/forms';
import {HttpTestModule, NavigationTestModule} from '@lc-test-modules';
import {ToastrModule, ToastrService} from 'ngx-toastr';
import {LoggerService} from '@lc-logger-service';
import {SellerMockService} from '../services/seller-mock.service';
import {SellerService} from '../services/seller.service';
import {SellerApiService} from '../services/seller-api.service';
import {StateNavigationService} from '../../../../services/state-navigation.service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoginService, NotificationService, ProfileApiService} from '@lc-services/*';
import {LoginServiceMock} from '../../../../services/core/login.service.mock';
import {SellerApiServiceMock} from '../services/seller-api.service.mock';
import {PipesModule} from '../../../../pipes/pipes.module';
import {OrganizationService} from '../../../organization/services/organization.service';
import {OrganizationApiService} from '../../../organization/services/organization-api.service';
import {OrganizationApiServiceMock} from '../../../organization/services/organization-api.service.mock';

describe('SellerDetailsComponent', () => {
  let component: SellerDetailsComponent;
  let fixture: ComponentFixture<SellerDetailsComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [ FormsModule,
        HttpTestModule.forRoot(),
        ToastrModule.forRoot(),
        NavigationTestModule.forRoot(),
        PipesModule],
      declarations: [SellerDetailsComponent],
      providers: [LoggerService,
        {provide: SellerService, useClass: SellerMockService},
        {provide: SellerApiService, useClass: SellerApiServiceMock},
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: OrganizationApiService, useClass: OrganizationApiServiceMock},
        OrganizationService, NotificationService, ToastrService, ProfileApiService, StateNavigationService],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    })
      .compileComponents();
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(SellerDetailsComponent);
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
