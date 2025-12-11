import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {TocMapComponent} from './toc-map.component';
import {LoggerService} from '@lc-logger-service';
import {HelpCenterService} from '../../help-center/help-center.service';
import {HelpCenterServiceMock} from '../../help-center/help-center.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {PxPipe} from '../../help-center/px.pipe';
import {NotificationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../services/core/notification.service.mock';
import {runA11yTests} from '../../../../spec-helper/a11y-tests.spec';
import {CommonComponentsModule} from '@lc-common-components';

describe('TocMapComponent', () => {
  let component: TocMapComponent;
  let fixture: ComponentFixture<TocMapComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonComponentsModule.forRoot(),
      ],
      declarations: [TocMapComponent, PxPipe],
      providers: [
        LoggerService,
        {provide: HelpCenterService, useClass: HelpCenterServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(TocMapComponent);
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
