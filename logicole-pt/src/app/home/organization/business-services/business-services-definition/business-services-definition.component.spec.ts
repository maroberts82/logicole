import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {BusinessServicesDefinitionComponent} from './business-services-definition.component';
import {runA11yTests} from '../../../../spec-helper/a11y-tests.spec';
import {LoggerService} from '@lc-logger-service';
import {StateNavigationService} from '../../../../services/state-navigation.service';
import {StateNavigationServiceMock} from '../../../../services/state-navigation.service.mock';
import {BusinessServiceDefinitionService} from '../services/business-service-definition.service';
import {BusinessServiceDefinitionServiceMock} from '../services/business-service-definition.service.mock';
import {UtilService} from '../../../../services/util.service';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {CurrencyPipe} from '@angular/common';
import {HttpTestModule} from '@lc-test-modules';
import {UtilServiceMock} from '../../../../services/util.service.mock';

describe('BusinessServicesDefinitionComponent', () => {
  let component: BusinessServicesDefinitionComponent;
  let fixture: ComponentFixture<BusinessServicesDefinitionComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [ BusinessServicesDefinitionComponent ],
      imports: [HttpTestModule],
      providers: [
        LoggerService,
        CurrencyPipe,
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: BusinessServiceDefinitionService, useClass: BusinessServiceDefinitionServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(BusinessServicesDefinitionComponent);
    component = fixture.componentInstance;
    component.businessServicesWrapperComponent.populateDataList = function (testArray) {};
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
