import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {MmcTestComponent} from './mmc-test.component';
import {LoggerService} from '@lc-logger-service';
import {CommonComponentsModule} from '@lc-common-components';
import {FormsModule, ReactiveFormsModule} from '@angular/forms';
import {PipesModule} from '../../../pipes/pipes.module';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {MmcApiService} from './mmc-api.service';
import {MmcApiServiceMock} from './mmc-api.service.mock';
import {runA11yTests} from '../../../spec-helper/a11y-tests.spec';
import {NotificationServiceMock} from '../../../services/core/notification.service.mock';
import {NotificationService} from '@lc-services/*';


describe('MmcTestComponent', () => {
  let component: MmcTestComponent;
  let fixture: ComponentFixture<MmcTestComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonComponentsModule.forRoot(),
        FormsModule,
        PipesModule.forRoot(),
        CommonComponentsModule.forRoot(),
        ReactiveFormsModule
      ],
      declarations: [MmcTestComponent],
      providers: [
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: MmcApiService, useClass: MmcApiServiceMock},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });

    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(MmcTestComponent);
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
