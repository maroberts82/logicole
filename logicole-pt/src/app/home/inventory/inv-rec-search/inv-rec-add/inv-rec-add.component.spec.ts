import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {InvRecAddComponent} from './inv-rec-add.component';
import {NavigationTestModule} from '@lc-test-modules';
import {LoggerService} from '@lc-services/*';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';

describe('InvRecAddComponent', () => {
  let component: InvRecAddComponent;
  let fixture: ComponentFixture<InvRecAddComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [NavigationTestModule.forRoot()],
      declarations: [InvRecAddComponent],
      providers: [LoggerService]
    })
      .compileComponents();

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(InvRecAddComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      const options: any = {rules: {'label': {enabled: false}}};

      a11yTests(fixture.nativeElement, options)
        .then((results) => {
          expect(results.violations.length).toBe(0, `${prettyPrintA11Y(results.violations)}`);
        })
        .catch((error) => {
          logger.error(`${error}`);
        });
    }));
  });

});
