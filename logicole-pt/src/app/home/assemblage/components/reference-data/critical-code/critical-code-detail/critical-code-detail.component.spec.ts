import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {CriticalCodeDetailComponent} from './critical-code-detail.component';
import {NgForm} from '@angular/forms';
import {LoggerService} from '@lc-logger-service';
import {StateNavigationService} from '../../../../../../services/state-navigation.service';
import {StateNavigationServiceMock} from '../../../../../../services/state-navigation.service.mock';
import {NotificationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../../../services/core/notification.service.mock';
import {UtilService} from '../../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../../services/util.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {runA11yTests} from '../../../../../../spec-helper/a11y-tests.spec';

describe('CriticalCodeDetailComponent', () => {
  let component: CriticalCodeDetailComponent;
  let fixture: ComponentFixture<CriticalCodeDetailComponent>;
  let loggerService: LoggerService;


  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [CriticalCodeDetailComponent, NgForm],
      providers: [
        LoggerService,
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: UtilService, useClass: UtilServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(CriticalCodeDetailComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
    loggerService = TestBed.inject(LoggerService);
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
