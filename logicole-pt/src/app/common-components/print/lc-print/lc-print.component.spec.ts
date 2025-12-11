import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {LcPrintComponent} from './lc-print.component';
import {runA11yTests} from '../../../spec-helper/a11y-tests.spec';
import {LoggerService} from '@lc-logger-service';
import {PrintService} from '@lc-common-components';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {StateNavigationService} from '../../../services/state-navigation.service';
import {StateNavigationServiceMock} from '../../../services/state-navigation.service.mock';

describe('LcPrintComponent', () => {
  let component: LcPrintComponent;
  let fixture: ComponentFixture<LcPrintComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [LcPrintComponent],
      providers: [
        PrintService,
        {StateNavigationService, StateNavigationServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LcPrintComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      const options: any = {rules: {'h2, h3, h5': {enabled: false}}};
      runA11yTests(fixture.nativeElement, loggerService, options);
    }));
  });
});
