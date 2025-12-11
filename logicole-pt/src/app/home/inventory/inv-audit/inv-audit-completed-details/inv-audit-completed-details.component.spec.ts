import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';
import {InvAuditCompletedDetailsComponent} from './inv-audit-completed-details.component';
import {HttpTestModule, NavigationTestModule} from '@lc-test-modules';
import {NO_ERRORS_SCHEMA} from '@angular/core';
import {StateService} from '@uirouter/angular';
import {UIRouter} from '@uirouter/core';
import {StateNavigationService} from 'app/services/state-navigation.service';
import {InvAuditsService} from '../services/inv-audits.service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService} from '@lc-services/*';
import {InvAuditApiService} from '../services/inv-audit-api.service';
import {ToastrModule} from 'ngx-toastr';
import {PipesModule} from '../../../../pipes/pipes.module';

describe('InvAuditCompletedDetailsComponent', () => {
  let component: InvAuditCompletedDetailsComponent;
  let fixture: ComponentFixture<InvAuditCompletedDetailsComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        HttpTestModule.forRoot(),
        NavigationTestModule.forRoot(),
        ToastrModule.forRoot(),
        PipesModule.forRoot(),
      ],
      declarations: [InvAuditCompletedDetailsComponent],
      schemas: [NO_ERRORS_SCHEMA],
      providers: [
        StateNavigationService,
        InvAuditsService,
        InvAuditApiService,
        {
          provide: StateService, useClass: class {
            public mockStateService = new StateService(new UIRouter());
          }
        },
      ],
    })
      .compileComponents();

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(InvAuditCompletedDetailsComponent);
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
