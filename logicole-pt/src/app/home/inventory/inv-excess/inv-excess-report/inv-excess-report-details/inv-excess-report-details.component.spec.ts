import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {ToastrModule} from 'ngx-toastr';
import {FormsModule} from '@angular/forms';
import {InvExcessService} from '../../../services/inv-excess.service';
import {InvExcessReportDetailsComponent} from './inv-excess-report-details.component';
import {LoggerService, NotificationService, ProfileApiService} from '@lc-services/*';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {HttpTestModule, NavigationTestModule} from '@lc-test-modules';
import {ProfileApiServiceMock} from '../../../../../services/core/profile-api.service.mock';
import {InvExcessServiceMock} from '../../../services/inv-excess.service.mock';


describe('InvExcessReportDetailsComponent', () => {
  let component: InvExcessReportDetailsComponent;
  let fixture: ComponentFixture<InvExcessReportDetailsComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [FormsModule, HttpTestModule.forRoot(), ToastrModule.forRoot(), NavigationTestModule.forRoot()],
      declarations: [InvExcessReportDetailsComponent],
      providers: [LoggerService, NotificationService,
      {provide: ProfileApiService, useClass: ProfileApiServiceMock},
      {provide: InvExcessService, useClass: InvExcessServiceMock, useValue: {}},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    })
      .compileComponents();

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(InvExcessReportDetailsComponent);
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
