import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {OrganizationTestComponent} from './organization-test.component';
import {LcElementCheckerDirective} from '../../../directives/lc-element-checker.directive';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {LoginService, NotificationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../services/core/notification.service.mock';
import {ProviderApiService} from '../../../services/provider-api.service';
import {runA11yTests} from '../../../spec-helper/a11y-tests.spec';
import {ProviderApiServiceMock} from '../../../services/provider-api.service.mock';
import {LoginServiceMock} from '../../../services/core/login.service.mock';
import {OrganizationService} from '../services/organization.service';
import {OrganizationServiceMock} from '../services/organization.service.mock';
import { CurrencyPipe } from '@angular/common';
import {OrganizationHierDataServiceMock} from '../services/organization-hier-data-service.mock';
import {OrganizationHierDataService} from '../services/organization-hier-data-service';
import {RoleApiService} from '../../../services/role-api.service';
import {RoleApiServiceMock} from '../../../services/role-api.service.mock';
import {DmlesSimpleTreeService} from '@lc-common-components';

describe('OrganizationTestComponent', () => {
  let component: OrganizationTestComponent;
  let fixture: ComponentFixture<OrganizationTestComponent>;
  let loggerService: LoggerService;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [OrganizationTestComponent]
    })
      .compileComponents();
  });

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
      ],
      declarations: [OrganizationTestComponent,
        LcElementCheckerDirective
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
      providers: [
        LoggerService, CurrencyPipe, DmlesSimpleTreeService,
        {provide: OrganizationService, useClass: OrganizationServiceMock},
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: ProviderApiService, useClass: ProviderApiServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: OrganizationHierDataService, useClass: OrganizationHierDataServiceMock},
        {provide: RoleApiService, useClass: RoleApiServiceMock}
      ]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(OrganizationTestComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      runA11yTests(fixture.nativeElement, loggerService);
    }));
  });
});
