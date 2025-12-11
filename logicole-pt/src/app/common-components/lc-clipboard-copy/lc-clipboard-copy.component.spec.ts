import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService, NotificationService} from '@lc-services/*';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {LcClipboardCopyComponent} from './lc-clipboard-copy.component';
import {NotificationServiceMock} from '../../services/core/notification.service.mock';

describe('LcClipboardCopyComponent', () => {
  let component: LcClipboardCopyComponent;
  let fixture: ComponentFixture<LcClipboardCopyComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [],
      providers: [LoggerService,
        {provide: NotificationService, useClass: NotificationServiceMock}],
      declarations: [LcClipboardCopyComponent],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LcClipboardCopyComponent);
    component = fixture.componentInstance;
    component.label = 'Test';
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
