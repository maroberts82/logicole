import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {LoggerService} from '@lc-logger-service';
import {CommonComponentsModule} from '@lc-common-components';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {PipesModule} from '../../../pipes/pipes.module';
import {runA11yTests} from '../../../spec-helper/a11y-tests.spec';
import {PurchaseCardReconciliationHistoryService} from '../services/purchase-card-reconciliation-history.service';
import {PurchaseCardReconciliationHistoryServiceMock} from '../services/purchase-card-reconciliation-history.service.mock';
import {PurchaseCardReconciliationHistoryComponent} from './purchase-card-reconciliation-history.component';


describe('PurchaseCardReconciliationHistoryComponent', () => {
  let component: PurchaseCardReconciliationHistoryComponent;
  let fixture: ComponentFixture<PurchaseCardReconciliationHistoryComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        PipesModule.forRoot(),
        CommonComponentsModule.forRoot(),
        BrowserAnimationsModule
      ],
      declarations: [
        PurchaseCardReconciliationHistoryComponent
      ],
      providers: [
        {provide: PurchaseCardReconciliationHistoryService, useClass: PurchaseCardReconciliationHistoryServiceMock},
      ],
    });
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(PurchaseCardReconciliationHistoryComponent);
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


