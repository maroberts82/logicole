import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {LoggerService, NotificationService} from '@lc-services/*';
import {FormsModule, ReactiveFormsModule} from '@angular/forms';
import {CommonComponentsModule} from '@lc-common-components';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {IconBalanceComponent} from './icon-balance.component';
import {PipesModule} from '../../../../pipes/pipes.module';
import {NotificationServiceMock} from '../../../../services/core/notification.service.mock';


describe('IconBalanceComponent', () => {
  let component: IconBalanceComponent;
  let fixture: ComponentFixture<IconBalanceComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        PipesModule.forRoot(),
        CommonComponentsModule.forRoot(),
        ReactiveFormsModule,
        FormsModule
      ],
      declarations: [IconBalanceComponent],
      providers: [
        {provide: NotificationService, useClass: NotificationServiceMock},
      ]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(IconBalanceComponent);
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
          logger.error(`${error}`);
        });
    }));
  });
});



