import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';
import {OrderSummaryFormGenerationComponent} from './order-summary-form-generation.component';
import {LoggerService} from '@lc-logger-service';
import {CommonComponentsModule} from '@lc-common-components';
import {HttpTestModule, NavigationTestModule} from '@lc-test-modules';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {FormsModule} from '@angular/forms';
import {ToastrModule} from 'ngx-toastr';
import {NO_ERRORS_SCHEMA} from '@angular/core';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {PipesModule} from '../../../../pipes/pipes.module';
import {FilterOnPipe} from '../../../../pipes/filter-on.pipe';

describe('OrderSummaryFormGenerationComponent', () => {
  let component: OrderSummaryFormGenerationComponent;
  let fixture: ComponentFixture<OrderSummaryFormGenerationComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [CommonComponentsModule, NavigationTestModule.forRoot(),
        BrowserAnimationsModule,
        FormsModule, HttpTestModule.forRoot(), ToastrModule.forRoot(), PipesModule],
      declarations: [OrderSummaryFormGenerationComponent],
      schemas: [NO_ERRORS_SCHEMA],
      providers: [LoggerService, FilterOnPipe],
    })
      .compileComponents();
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(OrderSummaryFormGenerationComponent);
    component = fixture.componentInstance;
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
