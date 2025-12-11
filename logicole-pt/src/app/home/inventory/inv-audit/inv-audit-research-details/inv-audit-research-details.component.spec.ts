import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {InvAuditResearchDetailsComponent} from './inv-audit-research-details.component';
import {HttpTestModule, NavigationTestModule} from '@lc-test-modules';
import {PipesModule} from '../../../../pipes/pipes.module';
import {InvAuditsService} from '../services/inv-audits.service';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {SidePanelService} from '../../../../services/side-panel.service';
import {LoggerService} from '@lc-services/*';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {ToastrModule} from 'ngx-toastr';
import {InvAuditApiService} from '../services/inv-audit-api.service';

describe('InvAuditResearchDetailsComponent', () => {
  let component: InvAuditResearchDetailsComponent;
  let fixture: ComponentFixture<InvAuditResearchDetailsComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        PipesModule,
        HttpTestModule.forRoot(),
        NavigationTestModule.forRoot(),
        ToastrModule.forRoot(),
      ],
      declarations: [InvAuditResearchDetailsComponent],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
      providers: [
        InvAuditsService,
        InvAuditApiService,
        SidePanelService,
      ],
    })
      .compileComponents();

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(InvAuditResearchDetailsComponent);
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
