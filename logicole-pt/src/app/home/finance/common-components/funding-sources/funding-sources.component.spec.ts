import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {FundingSourcesComponent} from './funding-sources.component';
import {LoggerService} from '@lc-logger-service';
import {PipesModule} from '../../../../pipes/pipes.module';
import {CommonComponentsModule} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {runA11yTests} from '../../../../spec-helper/a11y-tests.spec';
import {UtilService} from '../../../../services/util.service';
import {UtilServiceMock} from '../../../../services/util.service.mock';
import {SloaLineDisplayComponent} from '../sloa-line-display/sloa-line-display.component';

describe('FundingSourcesComponent', () => {
  let component: FundingSourcesComponent;
  let fixture: ComponentFixture<FundingSourcesComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        PipesModule.forRoot(),
        CommonComponentsModule.forRoot(),
        FormsModule,
        BrowserAnimationsModule
      ],
      declarations: [
        FundingSourcesComponent,
        SloaLineDisplayComponent,
      ],
      providers: [
        {provide: UtilService, useClass: UtilServiceMock},
      ],
    });
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(FundingSourcesComponent);
    loggerService = TestBed.inject(LoggerService);
    component = fixture.componentInstance;
    component.purchaseCard = {fundingSourceRef: {}} as any;
    fixture.detectChanges();
  });

  afterEach(() => {
    loggerService = null;
    component = null;
    fixture = null;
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
