import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {LoggerService} from '@lc-logger-service';
import {PipesModule} from '../../../../pipes/pipes.module';
import {CommonComponentsModule} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {runA11yTests} from '../../../../spec-helper/a11y-tests.spec';
import {FundingNodesComponent} from './funding-nodes.component';

describe('FundingNodesComponent', () => {
  let component: FundingNodesComponent;
  let fixture: ComponentFixture<FundingNodesComponent>;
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
        FundingNodesComponent
      ],
    });
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(FundingNodesComponent);
    loggerService = TestBed.inject(LoggerService);
    component = fixture.componentInstance;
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

