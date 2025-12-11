import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {BusinessServiceDefinitionAddUpdateComponent} from './business-service-definition-add-update.component';
import {HttpTestModule} from '@lc-test-modules';
import {LoggerService} from '@lc-logger-service';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {BusinessServiceDefinitionService} from '../../services/business-service-definition.service';
import {BusinessServiceDefinitionServiceMock} from '../../services/business-service-definition.service.mock';
import {FormsModule} from '@angular/forms';
import {CurrencyPipe} from '@angular/common';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {runA11yTests} from '../../../../../spec-helper/a11y-tests.spec';
import {RoleApiService} from '../../../../../services/role-api.service';
import {RoleApiServiceMock} from '../../../../../services/role-api.service.mock';
import {NotificationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {CommonComponentsModule} from '@lc-common-components';

describe('BusinessServiceDefinitionAddUpdateComponent', () => {
  let component: BusinessServiceDefinitionAddUpdateComponent;
  let fixture: ComponentFixture<BusinessServiceDefinitionAddUpdateComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [ BusinessServiceDefinitionAddUpdateComponent ],
      imports: [
        HttpTestModule,
        CommonComponentsModule.forRoot(),
        FormsModule],
      providers: [
        LoggerService,
        CurrencyPipe,
        {provide: RoleApiService, useClass: RoleApiServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: BusinessServiceDefinitionService, useClass: BusinessServiceDefinitionServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(BusinessServiceDefinitionAddUpdateComponent);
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
