import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {LiveTransactionHistoryRequirementComponent} from './live-transaction-history-requirement.component';
import {FormsModule} from '@angular/forms';
import {CommonComponentsModule} from '@lc-common-components';
import {PipesModule} from '../../../../../../pipes/pipes.module';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {StateNavigationService} from '@lc-services/*';
import {StateNavigationServiceMock} from '../../../../../../services/state-navigation.service.mock';
import {UtilService} from '../../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../../services/util.service.mock';
import {runA11yTests} from '../../../../../../spec-helper/a11y-tests.spec';

describe('LiveTransactionHistoryRequirementComponent', () => {
  let component: LiveTransactionHistoryRequirementComponent;
  let fixture: ComponentFixture<LiveTransactionHistoryRequirementComponent>;
  let loggerService: LoggerService;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [LiveTransactionHistoryRequirementComponent],
      imports: [
        FormsModule,
        CommonComponentsModule.forRoot(),
        PipesModule.forRoot(),
        BrowserAnimationsModule
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
      providers: [
        LoggerService,
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: UtilService, useClass: UtilServiceMock}
      ]
    }).compileComponents();

    loggerService = TestBed.inject(LoggerService);
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(LiveTransactionHistoryRequirementComponent);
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
