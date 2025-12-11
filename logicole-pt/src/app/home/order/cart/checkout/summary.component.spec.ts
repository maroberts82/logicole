import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {SummaryComponent} from './summary.component';
import {LoggerService} from '@lc-services/*';
import {CommonComponentsModule} from '@lc-common-components';
import {HttpTestModule, NavigationTestModule} from '@lc-test-modules';
import {PipesModule} from '../../../../pipes/pipes.module';
import {FilterOnPipe} from '../../../../pipes/filter-on.pipe';
import {ToastrModule} from 'ngx-toastr';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';

describe('SummaryComponent', () => {
  let component: SummaryComponent;
  let fixture: ComponentFixture<SummaryComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [CommonComponentsModule, NavigationTestModule.forRoot(),
        HttpTestModule.forRoot(), ToastrModule.forRoot(), PipesModule],
      declarations: [SummaryComponent],
      providers: [LoggerService, FilterOnPipe],
    })
      .compileComponents();
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(SummaryComponent);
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
