import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {ConsumersComponent} from './consumers.component';
import {runA11yTests} from '../../../../spec-helper/a11y-tests.spec';
import {LoggerService} from '@lc-logger-service';
import {StateNavigationService} from '../../../../services/state-navigation.service';
import {StateNavigationServiceMock} from '../../../../services/state-navigation.service.mock';
import {OrganizationServiceMock} from '../../services/organization.service.mock';
import {OrganizationService} from '../../services/organization.service';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {CurrencyPipe} from '@angular/common';

describe('ConsumersComponent', () => {
  let component: ConsumersComponent;
  let fixture: ComponentFixture<ConsumersComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [ConsumersComponent],
      providers: [
        LoggerService,
        CurrencyPipe,
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: OrganizationService, useClass: OrganizationServiceMock}

      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]

    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ConsumersComponent);
    component = fixture.componentInstance;
    component.consumersWrapperComponent.populateDataList = function (testArray) {};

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
